// Supabase Edge Function: create-subscription (Mercado Pago Preapproval API)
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

    const admin = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    const { data: plan, error: planErr } = await admin
      .from("subscription_plans")
      .select("*")
      .eq("slug", "premium_monthly")
      .eq("is_active", true)
      .single();
    if (planErr || !plan) throw new Error("Plano Premium não encontrado");

    const mpToken = Deno.env.get("MERCADO_PAGO_ACCESS_TOKEN")!;
    const mpResp = await fetch("https://api.mercadopago.com/preapproval", {
      method: "POST",
      headers: {
        Authorization: `Bearer ${mpToken}`,
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        reason: `${plan.name} - Mensal`,
        external_reference: user.id,
        payer_email: user.email,
        auto_recurring: {
          frequency: 1,
          frequency_type: "months",
          transaction_amount: Number((plan.price_cents / 100).toFixed(2)),
          currency_id: "BRL",
        },
        back_url: "anjofit://premium/return",
        status: "pending",
      }),
    });

    const mpData = await mpResp.json();
    if (!mpResp.ok) throw new Error(mpData?.message ?? "Erro ao criar assinatura no Mercado Pago");

    const { data: sub, error: subErr } = await admin
      .from("subscriptions")
      .insert({
        user_id: user.id,
        plan_id: plan.id,
        mp_preapproval_id: String(mpData.id),
        status: mpData.status ?? "pending",
        auto_renew: true,
      })
      .select()
      .single();

    if (subErr) throw subErr;

    return new Response(JSON.stringify({
      subscription_id: sub.id,
      mp_preapproval_id: sub.mp_preapproval_id,
      status: sub.status,
      init_point: mpData.init_point,
    }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
  } catch (err) {
    return new Response(JSON.stringify({ error: (err as Error).message }), {
      status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" }
    });
  }
});
