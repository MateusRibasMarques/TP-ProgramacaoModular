export function iniciais(nome) {
  const partes = String(nome ?? "")
    .replace(/^(Dr|Dra)\.?\s+/i, "")
    .trim()
    .split(/\s+/)
    .filter(Boolean);
  if (partes.length === 0) return "?";
  const primeira = partes[0][0];
  const ultima = partes.length > 1 ? partes[partes.length - 1][0] : "";
  return (primeira + ultima).toUpperCase();
}

export function apenasDigitos(valor) {
  return String(valor ?? "").replace(/\D/g, "");
}
