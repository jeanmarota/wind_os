import { useEffect, useState } from "react";

export default function App() {
  const [statusApi, setStatusApi] = useState("Aguardando conexao com o backend...");

  useEffect(() => {
    fetch("http://localhost:8081/api/status")
      .then((res) => res.json())
      .then((data) => {
        setStatusApi(`${data.sistema} - ${data.status} (${data.camada})`);
      })
      .catch(() => {
        setStatusApi("Base React iniciada (backend nao iniciado no momento)");
      });
  }, []);

  return (
    <main style={{ fontFamily: "sans-serif", padding: "24px" }}>
      <h1>WindOS</h1>
      <p>Base inicial integrada com React e Spring Boot (sem mapeamento).</p>
      <p><strong>Estado da API:</strong> {statusApi}</p>
    </main>
  );
}