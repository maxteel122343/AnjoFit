// Supabase Edge Function: create-pix-payment
// Secrets necessários no Supabase:
//   MERCADO_PAGO_ACCESS_TOKEN, SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, SUPABASE_ANON_KEY
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: corsHeaders });

  try {
    const authHeader = req.headers.get("Authorization") ?? "";
    const supabaseUser = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_ANON_KEY")!,
      { global: { headers: { Authorization: authHeader } } }
    );
    const { data: { user }, error: authError } = await supabaseUser.auth.getUser();
    if (authError || !user) {
      return new Response(JSON.stringify({ error: "Não autenticado" }), {
        status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" }
      });
    }

    const body = await req.json();
    const { gift_id, recipient_id, institution_id, custom_amount_cents, message } = body;

    const admin = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    let amountCents = Number(custom_amount_cents ?? 0);
    let sharePct = 10;
    let description = "Doação AnjoFit";

    if (gift_id) {
      const { data: gift, error: giftErr } = await admin
        .from("digital_gifts")
        .select("id, name, price_cents, recipient_share_pct")
        .eq("id", gift_id)
        .eq("is_active", true)
        .single();
      if (giftErr || !gift) throw new Error("Presente não encontrado");
      amountCents = gift.price_cents;
      sharePct = gift.recipient_share_pct;
      description = `AnjoFit - ${gift.name}`;
    }

    if (!Number.isFinite(amountCents) || amountCents < 100) {
      throw new Error("Valor mínimo é R$ 1,00");
    }

    const shareCents = recipient_id ? Math.round((amountCents * sharePct) / 100) : 0;
    const idempotencyKey = crypto.randomUUID();
    const mpToken = Deno.env.get("MERCADO_PAGO_ACCESS_TOKEN")!;

    const mpResp = await fetch("https://api.mercadopago.com/v1/payments", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${mpToken}`,
        "Content-Type": "application/json",
        "X-Idempotency-Key": idempotencyKey,
      },
      body: JSON.stringify({
        transaction_amount: Number((amountCents / 100).toFixed(2)),
        description,
        payment_method_id: "pix",
        payer: { email: user.email ?? "apoiador@anjofit.app" },
        notification_url: `${Deno.env.get("SUPABASE_URL")}/functions/v1/mercadopago-webhook`,
      }),
    });

    const mpData = await mpResp.json();
    if (!mpResp.ok) {
      throw new Error(mpData?.message ?? "Falha ao criar pagamento Pix no Mercado Pago");
    }

    const txData = mpData?.point_of_interaction?.transaction_data ?? {};
    const { data: donation, error: insErr } = await admin
      .from("donations")
      .insert({
        donor_id: user.id,
        recipient_id: recipient_id ?? null,
        institution_id: institution_id ?? null,
        gift_id: gift_id ?? null,
        amount_cents: amountCents,
        recipient_share_cents: shareCents,
        message: String(message ?? "").slice(0, 280),
        mp_payment_id: String(mpData.id),
        mp_status: mpData.status ?? "pending",
        pix_qr_code: txData.qr_code ?? null,
        pix_qr_code_base64: txData.qr_code_base64 ?? null,
        pix_expires_at: mpData.date_of_expiration ?? null,
      })
      .select()
      .single();

    if (insErr) throw insErr;

    return new Response(JSON.stringify({
      donation_id: donation.id,
      mp_payment_id: donation.mp_payment_id,
      status: donation.mp_status,
      amount_cents: donation.amount_cents,
      qr_code: donation.pix_qr_code,
      qr_code_base64: donation.pix_qr_code_base64,
      expires_at: donation.pix_expires_at,
    }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
  } catch (err) {
    return new Response(JSON.stringify({ error: (err as Error).message }), {
      status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" }
    });
  }
});
