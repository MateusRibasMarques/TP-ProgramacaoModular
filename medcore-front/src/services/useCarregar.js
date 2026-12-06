import { useEffect, useState } from "react";

export function useCarregar(carregarFn) {
  const [estado, setEstado] = useState({ dados: null, carregando: true, erro: "" });
  const [versao, setVersao] = useState(0);

  useEffect(() => {
    let ativo = true;
    carregarFn()
      .then((dados) => ativo && setEstado({ dados, carregando: false, erro: "" }))
      .catch((e) => ativo && setEstado({ dados: null, carregando: false, erro: e.message }));
    return () => {
      ativo = false;
    };
  }, [carregarFn, versao]);

  return { ...estado, recarregar: () => setVersao((v) => v + 1) };
}
