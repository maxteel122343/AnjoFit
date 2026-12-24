// Supabase Edge Function: validate-gym-pass
// Validado exclusivamente por funcionários autorizados em gym_staff_roles.
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

async function sha256Hex(value: string): Promise<string> {
  const buf = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(value));
  return Array.from(new Uint8Array(buf)).map((b) => b.toString(16).padStart(2, "0")).join("");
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
    const { data: { user: staff }, error: authErr } = await supabaseUser.auth.getUser();
    if (authErr || !staff) return new Response(JSON.stringify({ error: "Não autenticado" }), { status: 401, headers: corsHeaders });

    const { gym_id, qr_payload, short_code } = await req.json();
    const admin = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    const { data: role } = await admin
      .from("gym_staff_roles")
      .select("id")
      .eq("gym_id", gym_id)
      .eq("user_id", staff.id)
      .eq("is_active", true)
      .maybeSingle();
    if (!role) return new Response(JSON.stringify({ error: "Sem permissão para validar nesta academia" }), { status: 403, headers: corsHeaders });

    let query = admin.from("gym_pass_redemptions").select("*, profiles(full_name), partner_gyms(name)").eq("gym_id", gym_id);
    if (qr_payload) {
      query = query.eq("token_hash", await sha256Hex(String(qr_payload).trim()));
    } else if (short_code) {
      query = query.eq("short_code", String(short_code).trim().toUpperCase());
    } else {
      throw new Error("Informe o QR Code ou código de 8 caracteres");
    }

    const { data: pass } = await query.order("issued_at", { ascending: false }).limit(1).maybeSingle();
    if (!pass) throw new Error("Bilhete não encontrado para esta academia");
    if (pass.status === "redeemed") throw new Error("Este bilhete já foi utilizado!");
    if (new Date(pass.expires_at) < new Date()) throw new Error("QR Code expirado. Peça ao aluno para gerar um novo.");

    const { error: updErr } = await admin
      .from("gym_pass_redemptions")
      .update({
        status: "redeemed",
        redeemed_at: new Date().toISOString(),
        validated_by_staff_id: staff.id,
      })
      .eq("id", pass.id)
      .eq("status", "issued");

    if (updErr) {
      throw new Error("Benefício mensal já resgatado nesta academia neste mês.");
    }

    await admin.from("notifications").insert({
      user_id: pass.user_id,
      type: "pass_redeemed",
      title: "Entrada liberada!",
      body: `Seu Bilhete Digital foi validado em ${pass.partner_gyms?.name}. Bom treino!`,
      data: { gym_id, pass_id: pass.id },
    });

    return new Response(JSON.stringify({
      approved: true,
      member_name: pass.profiles?.full_name ?? "Assinante Premium",
      gym_name: pass.partner_gyms?.name,
      billing_month: pass.billing_month,
    }), { headers: { ...corsHeaders, "Content-Type": "application/json" } });
  } catch (err) {
    return new Response(JSON.stringify({ approved: false, error: (err as Error).message }), {
      status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" }
    });
  }
});
