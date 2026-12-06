const BASE_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

export async function requisicao(caminho, { metodo = "GET", corpo } = {}) {
  let resposta;
  try {
    resposta = await fetch(`${BASE_URL}${caminho}`, {
      method: metodo,
      headers: corpo ? { "Content-Type": "application/json" } : undefined,
      body: corpo ? JSON.stringify(corpo) : undefined,
    });
  } catch {
    throw new Error("Não foi possível conectar ao servidor. Verifique se a API está no ar.");
  }

  if (resposta.status === 204) return null;

  const texto = await resposta.text();
  const dados = texto ? JSON.parse(texto) : null;

  if (!resposta.ok) {
    throw new Error(dados?.erro ?? `Erro ${resposta.status} ao processar a requisição.`);
  }
  return dados;
}

export const api = {
  get: (caminho) => requisicao(caminho),
  post: (caminho, corpo) => requisicao(caminho, { metodo: "POST", corpo }),
  put: (caminho, corpo) => requisicao(caminho, { metodo: "PUT", corpo }),
  delete: (caminho) => requisicao(caminho, { metodo: "DELETE" }),
};
