// Supabase Edge Function: generate-gym-pass
// Gera um Bilhete Digital QR Code único (expiração curta de 15 min) verificando 1 uso/mês/academia.
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

async function sha256Hex(value: string): Promise<string> {
  const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
}

function makeShortCode(): string {
  const chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  const bytes = crypto.getRandomValues(new Uint8Array(8));
  return Array.from(bytes).map((b) => chars[b % chars.length]).join("");
}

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
    if (authError || !user) return new Response(JSON.stringify({ error: "Não autenticado" }), { status: 401, headers: corsHeaders });

    const { gym_id } = await req.json();
    if (!gym_id) throw new Error("Academia não informada");

    const admin = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    const { data: sub } = await admin
      .from("subscriptions")
      .select("*")
      .eq("user_id", user.id)
      .eq("status", "authorized")
      .order("updated_at", { ascending: false })
      .limit(1)
      .maybeSingle();

    if (!sub || (sub.current_period_end && new Date(sub.current_period_end) < new Date())) {
      throw new Error("Assinatura AnjoFit Premium não está ativa");
    }

    const { data: gym } = await admin
      .from("partner_gyms")
      .select("id, name, is_active")
      .eq("id", gym_id)
      .single();
    if (!gym || !gym.is_active) throw new Error("Esta academia não está ativa na rede parceira");

    const billingMonth = new Intl.DateTimeFormat("en-CA", {
      timeZone: "America/Sao_Paulo", year: "numeric", month: "2-digit"
    }).format(new Date()).slice(0, 7);

    const { data: used } = await admin
      .from("gym_pass_redemptions")
      .select("id, redeemed_at")
      .eq("user_id", user.id)
      .eq("gym_id", gym_id)
      .eq("billing_month", billingMonth)
      .eq("status", "redeemed")
      .maybeSingle();

    if (used) {
      throw new Error(`Benefício já utilizado em ${gym.name} neste mês (${billingMonth}).`);
    }

    const rawToken = `AF1.${gym.id}.${crypto.randomUUID()}`;
    const tokenHash = await sha256Hex(rawToken);
    const shortCode = makeShortCode();
    const expiresAt = new Date(Date.now() + 15 * 60 * 1000).toISOString();

    const { data: pass, error: insErr } = await admin
      .from("gym_pass_redemptions")
      .insert({
        user_id: user.id,
        subscription_id: sub.id,
        gym_id: gym.id,
        billing_month: billingMonth,
        token_hash: tokenHash,
        short_code: shortCode,
        status: "issued",
        expires_at: expiresAt,
      })
      .select()
      .single();

    if (insErr) throw insErr;

    return new Response(JSON.stringify({
      pass_id: pass.id,
      gym_name: gym.name,
      billing_month: billingMonth,
      qr_payload: rawToken,
      short_code: shortCode,
      expires_at: expiresAt,
    }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
  } catch (err) {
    return new Response(JSON.stringify({ error: (err as Error).message }), {
      status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" }
    });
  }
});
