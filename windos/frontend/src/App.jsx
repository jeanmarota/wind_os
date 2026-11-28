import { useEffect, useState } from 'react';

function App() {
  const [statusApi, setStatusApi] = useState('Conectando...');
  const [usuario, setUsuario] = useState('');
  const [senha, setSenha] = useState('');
  const [resultadoLogin, setResultadoLogin] = useState('');

  useEffect(() => {
    fetch('http://localhost:8081/api/status')
      .then((res) => res.json())
      .then((data) => setStatusApi(data.mensagem || 'WindOS - online'))
      .catch(() => setStatusApi('Backend offline'));
  }, []);

  function fazerLogin(e) {
    e.preventDefault();

    fetch('http://localhost:8081/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ usuario, senha }),
    })
      .then((res) => res.json())
      .then((data) => setResultadoLogin(data.mensagem))
      .catch(() => setResultadoLogin('Erro ao conectar no servidor de login.'));
  }

  return (
    <div style={{ padding: '2rem', fontFamily: 'sans-serif', maxWidth: '400px' }}>
      <h1>WindOS</h1>
      <p><strong>Estado da API:</strong> {statusApi}</p>

      <hr style={{ margin: '1.5rem 0' }} />

      <h2>Login</h2>
      <form onSubmit={fazerLogin} style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        <input
          type="text"
          placeholder="Usuário"
          value={usuario}
          onChange={(e) => setUsuario(e.target.value)}
        />
        <input
          type="password"
          placeholder="Senha"
          value={senha}
          onChange={(e) => setSenha(e.target.value)}
        />
        <button type="submit">Entrar</button>
      </form>

      {resultadoLogin && (
        <p style={{ marginTop: '1rem' }}>
          <strong>Resultado:</strong> {resultadoLogin}
        </p>
      )}
    </div>
  );
}

export default App;