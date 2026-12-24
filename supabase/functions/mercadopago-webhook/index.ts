// Supabase Edge Function: mercadopago-webhook (Pix + Preapproval)
// Valida HMAC-SHA256 no header x-signature antes de consultar a API oficial do Mercado Pago.
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

async function verifySignature(xSignature: string, xRequestId: string, dataId: string, secret: string): Promise<boolean> {
  if (!xSignature || !secret) return false;
  const parts = Object.fromEntries(
    xSignature.split(",").map((kv) => kv.trim().split("=") as [string, string])
  );
  const ts = parts["ts"];
  const v1 = parts["v1"];
  if (!ts || !v1) return false;

  const manifest = `id:${dataId};request-id:${xRequestId};ts:${ts};`;
  const encoder = new TextEncoder();
  const key = await crypto.subtle.importKey(
    "raw", encoder.encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]
  );
  const sigBuf = await crypto.subtle.sign("HMAC", key, encoder.encode(manifest));
  const computed = Array.from(new Uint8Array(sigBuf))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
  return computed === v1;
}

Deno.serve(async (req) => {
  try {
    const url = new URL(req.url);
    const payload = await req.json().catch(() => ({}));
    const topic = url.searchParams.get("type") ?? payload?.type ?? "";
    const dataId = url.searchParams.get("data.id") ?? String(payload?.data?.id ?? "");
    const xSignature = req.headers.get("x-signature") ?? "";
    const xRequestId = req.headers.get("x-request-id") ?? "";
    const secret = Deno.env.get("MERCADO_PAGO_WEBHOOK_SECRET") ?? "";

    const valid = await verifySignature(xSignature, xRequestId, dataId, secret);
    if (!valid) {
      return new Response("Invalid signature", { status: 401 });
    }

    const mpToken = Deno.env.get("MERCADO_PAGO_ACCESS_TOKEN")!;
    const admin = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    if (topic === "payment" && dataId) {
      const resp = await fetch(`https://api.mercadopago.com/v1/payments/${dataId}`, {
        headers: { Authorization: `Bearer ${mpToken}` },
      });
      if (resp.ok) {
        const payment = await resp.json();
        await admin
          .from("donations")
          .update({
            mp_status: payment.status,
            paid_at: payment.status === "approved" ? payment.date_approved ?? new Date().toISOString() : null,
          })
          .eq("mp_payment_id", String(payment.id));
      }
    } else if (topic === "subscription_preapproval" && dataId) {
      const resp = await fetch(`https://api.mercadopago.com/preapproval/${dataId}`, {
        headers: { Authorization: `Bearer ${mpToken}` },
      });
      if (resp.ok) {
        const pre = await resp.json();
        const periodEnd = pre.next_payment_date
          ? new Date(pre.next_payment_date).toISOString()
          : new Date(Date.now() + 31 * 86400 * 1000).toISOString();

        const { data: sub } = await admin
          .from("subscriptions")
          .update({
            status: pre.status,
            current_period_start: new Date().toISOString(),
            current_period_end: periodEnd,
            next_billing_date: pre.next_payment_date ?? periodEnd,
            updated_at: new Date().toISOString(),
          })
          .eq("mp_preapproval_id", String(pre.id))
          .select("user_id")
          .single();

        if (sub && pre.status === "authorized") {
          await admin.from("notifications").insert({
            user_id: sub.user_id,
            type: "subscription_renewed",
            title: "Seus bilhetes do mês foram renovados!",
            body: "Aproveite 1 aula gratuita em cada academia parceira do AnjoFit Premium neste mês.",
            data: { preapproval_id: String(pre.id) },
          });
        }
      }
    }

    return new Response(JSON.stringify({ received: true }), {
      status: 200, headers: { "Content-Type": "application/json" }
    });
  } catch (err) {
    return new Response(JSON.stringify({ error: (err as Error).message }), { status: 500 });
  }
});
