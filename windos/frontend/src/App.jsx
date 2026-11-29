import { useEffect, useState } from "react";

const API_BASE = "http://localhost:8081/api";
const STORAGE_KEY = "windos_usuario";

export default function App() {
  const [modoAuth, setModoAuth] = useState("LOGIN");
  const [usuario, setUsuario] = useState("");
  const [senha, setSenha] = useState("");
  const [usuarioLogado, setUsuarioLogado] = useState(null);
  const [erro, setErro] = useState("");
  const [msg, setMsg] = useState("");
  const [carregando, setCarregando] = useState(false);

  const [cadPerfil, setCadPerfil] = useState("CLIENTE");
  const [cadId, setCadId] = useState("");
  const [cadNome, setCadNome] = useState("");
  const [cadEspecialidade, setCadEspecialidade] = useState("");
  const [cadEmail, setCadEmail] = useState("");
  const [cadSenha, setCadSenha] = useState("");

  const [perfilDados, setPerfilDados] = useState(null);
  const [ordens, setOrdens] = useState([]);
  const [consultaPecas, setConsultaPecas] = useState([]);

  const [tipoManutencao, setTipoManutencao] = useState("Preventiva");
  const [prazoOS, setPrazoOS] = useState("2026-12-10T18:00");
  const [descricaoOS, setDescricaoOS] = useState("");
  const [idAtivoOS, setIdAtivoOS] = useState("1");
  const [idChamadoOS, setIdChamadoOS] = useState("");
  const [matTecnicoOS, setMatTecnicoOS] = useState("101");

  const [editIdOS, setEditIdOS] = useState(null);
  const [editStatus, setEditStatus] = useState("Em Execução");
  const [editDescricao, setEditDescricao] = useState("");
  const [editPrazo, setEditPrazo] = useState("");
  const [editObs, setEditObs] = useState("");

  useEffect(() => {
    const salvo = localStorage.getItem(STORAGE_KEY);
    if (salvo) {
      try {
        setUsuarioLogado(JSON.parse(salvo));
      } catch {
        localStorage.removeItem(STORAGE_KEY);
      }
    }
  }, []);

  async function carregarDadosSessao(userObj) {
    try {
      const [resPerfil, resOs, resConsulta] = await Promise.all([
        fetch(`${API_BASE}/perfil?perfil=${encodeURIComponent(userObj.perfil)}&id=${encodeURIComponent(userObj.id)}`),
        fetch(`${API_BASE}/os?perfil=${encodeURIComponent(userObj.perfil)}&id=${encodeURIComponent(userObj.id)}`),
        fetch(`${API_BASE}/consultas/pecas-status`),
      ]);
      if (resPerfil.ok) setPerfilDados(await resPerfil.json());
      if (resOs.ok) setOrdens(await resOs.json());
      if (resConsulta.ok) setConsultaPecas(await resConsulta.json());
    } catch {
      setErro("Falha ao carregar dados do backend.");
    }
  }

  useEffect(() => {
    if (usuarioLogado) {
      carregarDadosSessao(usuarioLogado);
    }
  }, [usuarioLogado]);

  async function handleLogin(e) {
    e.preventDefault();
    setErro("");
    setMsg("");
    setCarregando(true);
    try {
      const res = await fetch(`${API_BASE}/auth/login`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ usuario: usuario.trim(), senha }),
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Usuário ou senha inválidos.");
        return;
      }
      setUsuarioLogado(dados);
      localStorage.setItem(STORAGE_KEY, JSON.stringify(dados));
      setSenha("");
    } catch {
      setErro("Não foi possível conectar ao backend em http://localhost:8081.");
    } finally {
      setCarregando(false);
    }
  }

  async function handleCadastro(e) {
    e.preventDefault();
    setErro("");
    setMsg("");
    setCarregando(true);
    try {
      const payload = {
        perfil: cadPerfil,
        email: cadEmail.trim(),
        senha: cadSenha,
      };
      if (cadPerfil === "CLIENTE") {
        payload.cnpj = cadId.trim();
        payload.nomeEmpresa = cadNome.trim();
      } else {
        payload.matricula = cadId.trim();
        payload.nome = cadNome.trim();
        if (cadPerfil === "TECNICO") {
          payload.especialidade = cadEspecialidade.trim() || "Eletromecânica";
        }
      }
      const res = await fetch(`${API_BASE}/auth/cadastro`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Erro ao cadastrar.");
        return;
      }
      setMsg(`Cadastro realizado (${dados.perfil}). Já pode fazer login.`);
      setModoAuth("LOGIN");
      setUsuario(cadEmail.trim());
    } catch {
      setErro("Erro ao conectar ao servidor.");
    } finally {
      setCarregando(false);
    }
  }

  async function handleCriarOS(e) {
    e.preventDefault();
    setErro("");
    setMsg("");
    try {
      const res = await fetch(`${API_BASE}/os`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          perfil: usuarioLogado.perfil,
          matGestor: usuarioLogado.id,
          tipoManutencao,
          prazoOS,
          descricao: descricaoOS,
          idAtivo: idAtivoOS ? Number(idAtivoOS) : null,
          idChamado: idChamadoOS ? Number(idChamadoOS) : null,
          matTecnico: matTecnicoOS ? Number(matTecnicoOS) : null,
        }),
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Não foi possível criar OS.");
        return;
      }
      setDescricaoOS("");
      setIdChamadoOS("");
      setMsg(dados.mensagem || "OS criada.");
      await carregarDadosSessao(usuarioLogado);
    } catch {
      setErro("Erro ao criar OS.");
    }
  }

  function prepararEdicao(os) {
    setEditIdOS(os.idOS);
    setEditStatus(os.statusOS);
    setEditDescricao(os.descricao || "");
    setEditPrazo((os.prazoOS || "").slice(0, 16).replace(" ", "T"));
    setEditObs(os.observacoes || "");
  }

  async function handleSalvarEdicaoGestor(e) {
    e.preventDefault();
    setErro("");
    setMsg("");
    try {
      const res = await fetch(`${API_BASE}/os/${editIdOS}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          perfil: "GESTOR",
          statusOS: editStatus,
          descricao: editDescricao,
          prazoOS: editPrazo,
          observacoes: editObs,
        }),
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Erro ao atualizar OS.");
        return;
      }
      setEditIdOS(null);
      setMsg(dados.mensagem || "OS atualizada.");
      await carregarDadosSessao(usuarioLogado);
    } catch {
      setErro("Erro ao atualizar OS.");
    }
  }

  async function handleAcaoTecnico(idOS, acaoTecnico, observacoes) {
    setErro("");
    setMsg("");
    try {
      const res = await fetch(`${API_BASE}/os/${idOS}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          perfil: "TECNICO",
          matTecnico: usuarioLogado.id,
          acaoTecnico,
          observacoes: observacoes || (acaoTecnico === "CONCLUIR" ? "Execução concluída em campo." : "Check-in realizado em campo."),
        }),
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Erro na atualização do técnico.");
        return;
      }
      setMsg(dados.mensagem || "OS atualizada.");
      await carregarDadosSessao(usuarioLogado);
    } catch {
      setErro("Erro na operação do técnico.");
    }
  }

  async function handleExcluirOS(idOS) {
    setErro("");
    setMsg("");
    try {
      const res = await fetch(`${API_BASE}/os/${idOS}?perfil=${encodeURIComponent(usuarioLogado.perfil)}`, {
        method: "DELETE",
      });
      const dados = await res.json();
      if (!res.ok) {
        setErro(dados.erro || "Erro ao excluir OS.");
        return;
      }
      setMsg(dados.mensagem || "OS excluída.");
      await carregarDadosSessao(usuarioLogado);
    } catch {
      setErro("Erro ao excluir OS.");
    }
  }

  function handleLogout() {
    setUsuarioLogado(null);
    setPerfilDados(null);
    setOrdens([]);
    setUsuario("");
    setSenha("");
    setErro("");
    setMsg("");
    localStorage.removeItem(STORAGE_KEY);
  }

  if (usuarioLogado) {
    return (
      <main style={{ maxWidth: 920, margin: "32px auto", padding: 20, fontFamily: "sans-serif" }}>
        <header style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
          <div>
            <h1 style={{ margin: 0 }}>WindOS</h1>
            <small>
              Perfil: <strong>{usuarioLogado.perfil}</strong> | Conta: <strong>{usuarioLogado.usuario}</strong>
            </small>
          </div>
          <button onClick={handleLogout} style={{ padding: "8px 14px", cursor: "pointer" }}>
            Sair
          </button>
        </header>

        {erro && <p style={{ color: "crimson" }}>{erro}</p>}
        {msg && <p style={{ color: "green" }}>{msg}</p>}

        <section style={{ marginTop: 20, padding: 14, border: "1px solid #ccc" }}>
          <h2>Meu Perfil</h2>
          {perfilDados ? (
            <pre style={{ margin: 0 }}>{JSON.stringify(perfilDados, null, 2)}</pre>
          ) : (
            <p>Carregando perfil...</p>
          )}
        </section>

        {usuarioLogado.perfil === "GESTOR" && (
          <section style={{ marginTop: 20, padding: 14, border: "1px solid #ccc" }}>
            <h2>Criar Nova Ordem de Serviço</h2>
            <form onSubmit={handleCriarOS} style={{ display: "grid", gap: 10 }}>
              <label>
                Tipo de Manutenção:
                <select value={tipoManutencao} onChange={(e) => setTipoManutencao(e.target.value)} style={{ marginLeft: 8 }}>
                  <option value="Preventiva">Preventiva</option>
                  <option value="Corretiva">Corretiva</option>
                </select>
              </label>
              <label>
                Prazo (SLA):
                <input type="datetime-local" value={prazoOS} onChange={(e) => setPrazoOS(e.target.value)} required style={{ marginLeft: 8 }} />
              </label>
              <label>
                ID do Ativo:
                <input type="number" value={idAtivoOS} onChange={(e) => setIdAtivoOS(e.target.value)} style={{ marginLeft: 8 }} />
              </label>
              <label>
                ID do Chamado (opcional, para Corretiva):
                <input type="number" value={idChamadoOS} onChange={(e) => setIdChamadoOS(e.target.value)} style={{ marginLeft: 8 }} />
              </label>
              <label>
                Matrícula Técnico (ex: 101, 102, 103, 104):
                <input type="number" value={matTecnicoOS} onChange={(e) => setMatTecnicoOS(e.target.value)} style={{ marginLeft: 8 }} />
              </label>
              <label>
                Descrição:
                <input type="text" value={descricaoOS} onChange={(e) => setDescricaoOS(e.target.value)} required style={{ width: "100%", padding: 6 }} />
              </label>
              <button type="submit" style={{ padding: 8, cursor: "pointer", width: 180 }}>
                Criar OS
              </button>
            </form>
          </section>
        )}

        <section style={{ marginTop: 20, padding: 14, border: "1px solid #ccc" }}>
          <h2>Ordens de Serviço</h2>
          {ordens.length === 0 ? (
            <p>Nenhuma ordem de serviço encontrada para este perfil.</p>
          ) : (
            <ul style={{ display: "grid", gap: 10, paddingLeft: 18 }}>
              {ordens.map((os) => (
                <li key={os.idOS}>
                  <strong>OS #{os.idOS}</strong> — {os.descricao} | <strong>{os.tipoManutencao}</strong> |{" "}
                  <strong>{os.statusOS}</strong> | Prazo: {os.prazoOS}
                  {os.observacoes && <div>Obs: {os.observacoes}</div>}

                  {usuarioLogado.perfil === "GESTOR" && (
                    <div style={{ marginTop: 6, display: "flex", gap: 8 }}>
                      <button onClick={() => prepararEdicao(os)} style={{ cursor: "pointer" }}>
                        Editar
                      </button>
                      <button onClick={() => handleExcluirOS(os.idOS)} style={{ cursor: "pointer", color: "crimson" }}>
                        Excluir
                      </button>
                    </div>
                  )}

                  {usuarioLogado.perfil === "TECNICO" && (
                    <div style={{ marginTop: 6, display: "flex", gap: 8 }}>
                      <button onClick={() => handleAcaoTecnico(os.idOS, "CHECKIN", os.observacoes)} style={{ cursor: "pointer" }}>
                        Check-in / Em Execução
                      </button>
                      <button onClick={() => handleAcaoTecnico(os.idOS, "CONCLUIR", os.observacoes)} style={{ cursor: "pointer" }}>
                        Concluir OS
                      </button>
                    </div>
                  )}
                </li>
              ))}
            </ul>
          )}

          {editIdOS !== null && usuarioLogado.perfil === "GESTOR" && (
            <form onSubmit={handleSalvarEdicaoGestor} style={{ marginTop: 16, padding: 12, background: "#f5f5f5", display: "grid", gap: 8 }}>
              <h3>Editando OS #{editIdOS}</h3>
              <label>
                Status:
                <select value={editStatus} onChange={(e) => setEditStatus(e.target.value)} style={{ marginLeft: 8 }}>
                  <option value="Aberta">Aberta</option>
                  <option value="Em Execução">Em Execução</option>
                  <option value="Concluída">Concluída</option>
                </select>
              </label>
              <label>
                Prazo:
                <input type="datetime-local" value={editPrazo} onChange={(e) => setEditPrazo(e.target.value)} required style={{ marginLeft: 8 }} />
              </label>
              <label>
                Descrição:
                <input type="text" value={editDescricao} onChange={(e) => setEditDescricao(e.target.value)} required style={{ width: "100%", padding: 6 }} />
              </label>
              <label>
                Observações:
                <input type="text" value={editObs} onChange={(e) => setEditObs(e.target.value)} style={{ width: "100%", padding: 6 }} />
              </label>
              <div style={{ display: "flex", gap: 8 }}>
                <button type="submit" style={{ padding: "6px 12px", cursor: "pointer" }}>Salvar</button>
                <button type="button" onClick={() => setEditIdOS(null)} style={{ padding: "6px 12px", cursor: "pointer" }}>Cancelar</button>
              </div>
            </form>
          )}
        </section>

        <section style={{ marginTop: 20, padding: 14, border: "1px solid #ccc" }}>
          <h2>Consulta SQL — Peças Disponíveis e Reservadas por Tipo</h2>
          <ul>
            {consultaPecas.map((item, idx) => (
              <li key={idx}>
                {item.tipoPeca} — <strong>{item.statusPeca}</strong>: {item.quantidade} unidade(s)
              </li>
            ))}
          </ul>
        </section>
      </main>
    );
  }

  return (
    <main style={{ maxWidth: 440, margin: "40px auto", padding: 20, fontFamily: "sans-serif" }}>
      <h1>WindOS</h1>
      <div style={{ display: "flex", gap: 8, marginBottom: 16 }}>
        <button onClick={() => { setModoAuth("LOGIN"); setErro(""); setMsg(""); }} style={{ padding: "6px 12px", cursor: "pointer" }}>
          Fazer Login
        </button>
        <button onClick={() => { setModoAuth("CADASTRO"); setErro(""); setMsg(""); }} style={{ padding: "6px 12px", cursor: "pointer" }}>
          Cadastro
        </button>
      </div>

      {erro && <p style={{ color: "crimson" }}>{erro}</p>}
      {msg && <p style={{ color: "green" }}>{msg}</p>}

      {modoAuth === "LOGIN" ? (
        <form onSubmit={handleLogin} style={{ display: "flex", flexDirection: "column", gap: 12 }}>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            E-mail / Matrícula / CNPJ
            <input type="text" value={usuario} onChange={(e) => setUsuario(e.target.value)} required style={{ padding: 8 }} />
          </label>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            Senha
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required style={{ padding: 8 }} />
          </label>
          <button type="submit" disabled={carregando} style={{ padding: 10, cursor: "pointer" }}>
            {carregando ? "Entrando..." : "Entrar"}
          </button>

          <div style={{ fontSize: 12, color: "#555", marginTop: 8 }}>
            <strong>Credenciais iniciais:</strong>
            <ul style={{ margin: "4px 0 0 0", paddingLeft: 18 }}>
              <li>Gestor: fernanda.oliveira@windos.com.br / gest201</li>
              <li>Técnico: carlos.lima@windos.com.br / tec101</li>
              <li>Almoxarife: joao.santos@windos.com.br / alm301</li>
              <li>Cliente: contato@potiguareolica.com.br / cli111</li>
            </ul>
          </div>
        </form>
      ) : (
        <form onSubmit={handleCadastro} style={{ display: "flex", flexDirection: "column", gap: 10 }}>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            Perfil
            <select value={cadPerfil} onChange={(e) => setCadPerfil(e.target.value)} style={{ padding: 8 }}>
              <option value="CLIENTE">Cliente</option>
              <option value="TECNICO">Técnico</option>
              <option value="GESTOR">Gestor</option>
              <option value="ALMOXARIFE">Almoxarife</option>
            </select>
          </label>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            {cadPerfil === "CLIENTE" ? "CNPJ" : "Matrícula"}
            <input type="text" value={cadId} onChange={(e) => setCadId(e.target.value)} required style={{ padding: 8 }} />
          </label>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            {cadPerfil === "CLIENTE" ? "Nome da Empresa" : "Nome Completo"}
            <input type="text" value={cadNome} onChange={(e) => setCadNome(e.target.value)} required style={{ padding: 8 }} />
          </label>
          {cadPerfil === "TECNICO" && (
            <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
              Especialidade
              <input type="text" value={cadEspecialidade} onChange={(e) => setCadEspecialidade(e.target.value)} required style={{ padding: 8 }} />
            </label>
          )}
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            E-mail
            <input type="email" value={cadEmail} onChange={(e) => setCadEmail(e.target.value)} required style={{ padding: 8 }} />
          </label>
          <label style={{ display: "flex", flexDirection: "column", gap: 4 }}>
            Senha
            <input type="password" value={cadSenha} onChange={(e) => setCadSenha(e.target.value)} required style={{ padding: 8 }} />
          </label>
          <button type="submit" disabled={carregando} style={{ padding: 10, cursor: "pointer" }}>
            {carregando ? "Cadastrando..." : "Cadastrar"}
          </button>
        </form>
      )}
    </main>
  );
}