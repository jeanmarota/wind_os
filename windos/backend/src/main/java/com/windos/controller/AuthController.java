package com.windos.controller;

import com.windos.config.DataLoader;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AuthController {

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private static final DateTimeFormatter SQL_DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Map<String, Object> erroMap(String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("erro", msg);
        return m;
    }

    private Map<String, Object> msgMap(String msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("mensagem", msg);
        return m;
    }

    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String idTrim = body.get("usuario") == null ? "" : body.get("usuario").trim();
        String senha = body.get("senha") == null ? "" : body.get("senha");

        try (Connection conn = DataLoader.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT matGestor, nomeGestor, email, senha FROM Gestor WHERE email = ? OR CAST(matGestor AS VARCHAR) = ?")) {
                ps.setString(1, idTrim);
                ps.setString(2, idTrim);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && encoder.matches(senha, rs.getString("senha"))) {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("id", rs.getInt("matGestor"));
                    resp.put("nome", rs.getString("nomeGestor"));
                    resp.put("usuario", rs.getString("email"));
                    resp.put("perfil", "GESTOR");
                    return ResponseEntity.ok(resp);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT matTecnico, nomeTecnico, email, senha FROM Tecnico WHERE email = ? OR CAST(matTecnico AS VARCHAR) = ?")) {
                ps.setString(1, idTrim);
                ps.setString(2, idTrim);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && encoder.matches(senha, rs.getString("senha"))) {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("id", rs.getInt("matTecnico"));
                    resp.put("nome", rs.getString("nomeTecnico"));
                    resp.put("usuario", rs.getString("email"));
                    resp.put("perfil", "TECNICO");
                    return ResponseEntity.ok(resp);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT matAlmoxarife, nomeAlmoxarife, email, senha FROM Almoxarife WHERE email = ? OR CAST(matAlmoxarife AS VARCHAR) = ?")) {
                ps.setString(1, idTrim);
                ps.setString(2, idTrim);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && encoder.matches(senha, rs.getString("senha"))) {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("id", rs.getInt("matAlmoxarife"));
                    resp.put("nome", rs.getString("nomeAlmoxarife"));
                    resp.put("usuario", rs.getString("email"));
                    resp.put("perfil", "ALMOXARIFE");
                    return ResponseEntity.ok(resp);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT cnpj, nomeEmpresa, email, senha FROM Cliente WHERE email = ? OR cnpj = ?")) {
                ps.setString(1, idTrim);
                ps.setString(2, idTrim);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && encoder.matches(senha, rs.getString("senha"))) {
                    Map<String, Object> resp = new LinkedHashMap<>();
                    resp.put("id", rs.getString("cnpj"));
                    resp.put("nome", rs.getString("nomeEmpresa"));
                    resp.put("usuario", rs.getString("email"));
                    resp.put("perfil", "CLIENTE");
                    return ResponseEntity.ok(resp);
                }
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(erroMap("Usuário ou senha inválidos."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(erroMap(e.getMessage()));
        }
    }

    @PostMapping("/auth/cadastro")
    public ResponseEntity<?> cadastro(@RequestBody Map<String, Object> body) {
        String perfil = String.valueOf(body.getOrDefault("perfil", "")).toUpperCase().trim();
        String email = String.valueOf(body.getOrDefault("email", "")).trim();
        String senha = String.valueOf(body.getOrDefault("senha", "")).trim();
        String hash = encoder.encode(senha);

        try (Connection conn = DataLoader.getConnection()) {
            Map<String, Object> resp = new LinkedHashMap<>();
            if ("GESTOR".equals(perfil)) {
                int mat = Integer.parseInt(String.valueOf(body.get("matricula")).trim());
                String nome = String.valueOf(body.get("nome")).trim();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Gestor (matGestor, nomeGestor, email, senha) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, mat);
                    ps.setString(2, nome);
                    ps.setString(3, email);
                    ps.setString(4, hash);
                    ps.executeUpdate();
                }
                resp.put("id", mat);
                resp.put("nome", nome);
                resp.put("usuario", email);
                resp.put("perfil", "GESTOR");
                return ResponseEntity.status(HttpStatus.CREATED).body(resp);
            } else if ("TECNICO".equals(perfil)) {
                int mat = Integer.parseInt(String.valueOf(body.get("matricula")).trim());
                String nome = String.valueOf(body.get("nome")).trim();
                String esp = String.valueOf(body.getOrDefault("especialidade", "Eletromecânica")).trim();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Tecnico (matTecnico, nomeTecnico, especialidade, email, senha) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, mat);
                    ps.setString(2, nome);
                    ps.setString(3, esp);
                    ps.setString(4, email);
                    ps.setString(5, hash);
                    ps.executeUpdate();
                }
                resp.put("id", mat);
                resp.put("nome", nome);
                resp.put("usuario", email);
                resp.put("perfil", "TECNICO");
                return ResponseEntity.status(HttpStatus.CREATED).body(resp);
            } else if ("ALMOXARIFE".equals(perfil)) {
                int mat = Integer.parseInt(String.valueOf(body.get("matricula")).trim());
                String nome = String.valueOf(body.get("nome")).trim();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Almoxarife (matAlmoxarife, nomeAlmoxarife, email, senha) VALUES (?, ?, ?, ?)")) {
                    ps.setInt(1, mat);
                    ps.setString(2, nome);
                    ps.setString(3, email);
                    ps.setString(4, hash);
                    ps.executeUpdate();
                }
                resp.put("id", mat);
                resp.put("nome", nome);
                resp.put("usuario", email);
                resp.put("perfil", "ALMOXARIFE");
                return ResponseEntity.status(HttpStatus.CREATED).body(resp);
            } else if ("CLIENTE".equals(perfil)) {
                String cnpj = String.valueOf(body.get("cnpj")).trim();
                String nomeEmpresa = String.valueOf(body.get("nomeEmpresa")).trim();
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO Cliente (cnpj, nomeEmpresa, email, senha) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, cnpj);
                    ps.setString(2, nomeEmpresa);
                    ps.setString(3, email);
                    ps.setString(4, hash);
                    ps.executeUpdate();
                }
                resp.put("id", cnpj);
                resp.put("nome", nomeEmpresa);
                resp.put("usuario", email);
                resp.put("perfil", "CLIENTE");
                return ResponseEntity.status(HttpStatus.CREATED).body(resp);
            }
            return ResponseEntity.badRequest().body(erroMap("Perfil inválido."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> perfil(@RequestParam String perfil, @RequestParam String id) {
        String p = perfil == null ? "" : perfil.toUpperCase().trim();
        try (Connection conn = DataLoader.getConnection()) {
            Map<String, Object> resp = new LinkedHashMap<>();
            if ("GESTOR".equals(p)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT matGestor, nomeGestor, email FROM Gestor WHERE CAST(matGestor AS VARCHAR) = ? OR email = ?")) {
                    ps.setString(1, id);
                    ps.setString(2, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return ResponseEntity.notFound().build();
                    resp.put("perfil", "GESTOR");
                    resp.put("matricula", rs.getInt("matGestor"));
                    resp.put("nome", rs.getString("nomeGestor"));
                    resp.put("email", rs.getString("email"));
                    return ResponseEntity.ok(resp);
                }
            } else if ("TECNICO".equals(p)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT matTecnico, nomeTecnico, especialidade, email FROM Tecnico WHERE CAST(matTecnico AS VARCHAR) = ? OR email = ?")) {
                    ps.setString(1, id);
                    ps.setString(2, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return ResponseEntity.notFound().build();
                    resp.put("perfil", "TECNICO");
                    resp.put("matricula", rs.getInt("matTecnico"));
                    resp.put("nome", rs.getString("nomeTecnico"));
                    resp.put("especialidade", rs.getString("especialidade"));
                    resp.put("email", rs.getString("email"));
                    return ResponseEntity.ok(resp);
                }
            } else if ("ALMOXARIFE".equals(p)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT matAlmoxarife, nomeAlmoxarife, email FROM Almoxarife WHERE CAST(matAlmoxarife AS VARCHAR) = ? OR email = ?")) {
                    ps.setString(1, id);
                    ps.setString(2, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return ResponseEntity.notFound().build();
                    resp.put("perfil", "ALMOXARIFE");
                    resp.put("matricula", rs.getInt("matAlmoxarife"));
                    resp.put("nome", rs.getString("nomeAlmoxarife"));
                    resp.put("email", rs.getString("email"));
                    return ResponseEntity.ok(resp);
                }
            } else if ("CLIENTE".equals(p)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT cnpj, nomeEmpresa, email FROM Cliente WHERE cnpj = ? OR email = ?")) {
                    ps.setString(1, id);
                    ps.setString(2, id);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) return ResponseEntity.notFound().build();
                    resp.put("perfil", "CLIENTE");
                    resp.put("cnpj", rs.getString("cnpj"));
                    resp.put("nomeEmpresa", rs.getString("nomeEmpresa"));
                    resp.put("email", rs.getString("email"));
                    return ResponseEntity.ok(resp);
                }
            }
            return ResponseEntity.badRequest().body(erroMap("Perfil inválido."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @GetMapping("/os")
    public ResponseEntity<?> listarOs(@RequestParam String perfil, @RequestParam String id) {
        String p = perfil == null ? "" : perfil.toUpperCase().trim();
        String sql;
        if ("TECNICO".equals(p)) {
            sql = "SELECT DISTINCT os.idOS, os.tipoManutencao, os.statusOS, os.prazoOS, os.dataAbertura, " +
                  "os.dataCheckin, os.dataConclusao, os.observacoes, os.descricao, os.idAtivo, os.idChamado, os.matGestor " +
                  "FROM OrdemServico os " +
                  "JOIN Tecnico_OS tos ON os.idOS = tos.idOS " +
                  "JOIN Tecnico t ON tos.matTecnico = t.matTecnico " +
                  "WHERE CAST(t.matTecnico AS VARCHAR) = ? OR t.email = ? " +
                  "ORDER BY os.prazoOS ASC";
        } else if ("CLIENTE".equals(p)) {
            sql = "SELECT os.idOS, os.tipoManutencao, os.statusOS, os.prazoOS, os.dataAbertura, " +
                  "os.dataCheckin, os.dataConclusao, os.observacoes, os.descricao, os.idAtivo, os.idChamado, os.matGestor " +
                  "FROM OrdemServico os " +
                  "JOIN Ativo a ON os.idAtivo = a.idAtivo " +
                  "JOIN Cliente c ON a.cnpj = c.cnpj " +
                  "WHERE c.cnpj = ? OR c.email = ? " +
                  "ORDER BY os.prazoOS ASC";
        } else {
            sql = "SELECT idOS, tipoManutencao, statusOS, prazoOS, dataAbertura, " +
                  "dataCheckin, dataConclusao, observacoes, descricao, idAtivo, idChamado, matGestor " +
                  "FROM OrdemServico ORDER BY prazoOS ASC";
        }

        List<Map<String, Object>> lista = new ArrayList<>();
        try (Connection conn = DataLoader.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if ("TECNICO".equals(p) || "CLIENTE".equals(p)) {
                ps.setString(1, id);
                ps.setString(2, id);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("idOS", rs.getInt("idOS"));
                row.put("tipoManutencao", rs.getString("tipoManutencao"));
                row.put("statusOS", rs.getString("statusOS"));
                row.put("prazoOS", String.valueOf(rs.getTimestamp("prazoOS")));
                row.put("dataAbertura", String.valueOf(rs.getTimestamp("dataAbertura")));
                row.put("dataCheckin", rs.getTimestamp("dataCheckin") != null ? String.valueOf(rs.getTimestamp("dataCheckin")) : null);
                row.put("dataConclusao", rs.getTimestamp("dataConclusao") != null ? String.valueOf(rs.getTimestamp("dataConclusao")) : null);
                row.put("observacoes", rs.getString("observacoes"));
                row.put("descricao", rs.getString("descricao"));
                row.put("idAtivo", rs.getObject("idAtivo"));
                row.put("idChamado", rs.getObject("idChamado"));
                row.put("matGestor", rs.getInt("matGestor"));
                lista.add(row);
            }
            return ResponseEntity.ok(lista);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @PostMapping("/os")
    public ResponseEntity<?> criarOs(@RequestBody Map<String, Object> body) {
        String perfil = String.valueOf(body.getOrDefault("perfil", "")).toUpperCase().trim();
        if (!"GESTOR".equals(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erroMap("Apenas GESTOR pode criar OS."));
        }

        String tipo = String.valueOf(body.get("tipoManutencao")).trim();
        String prazo = String.valueOf(body.get("prazoOS")).trim().replace("T", " ");
        if (prazo.length() == 16) prazo += ":00";
        String desc = String.valueOf(body.get("descricao")).trim();
        Integer idAtivo = (body.get("idAtivo") == null || String.valueOf(body.get("idAtivo")).isBlank())
                ? null : Integer.parseInt(String.valueOf(body.get("idAtivo")));
        Integer idChamado = (body.get("idChamado") == null || String.valueOf(body.get("idChamado")).isBlank())
                ? null : Integer.parseInt(String.valueOf(body.get("idChamado")));
        int matGestor = Integer.parseInt(String.valueOf(body.get("matGestor")));
        Integer matTecnico = (body.get("matTecnico") == null || String.valueOf(body.get("matTecnico")).isBlank())
                ? null : Integer.parseInt(String.valueOf(body.get("matTecnico")));

        String agora = LocalDateTime.now().format(SQL_DT);

        try (Connection conn = DataLoader.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int novoId;
                String insertSql = "INSERT INTO OrdemServico (tipoManutencao, statusOS, prazoOS, dataAbertura, dataConclusao, dataCheckin, observacoes, descricao, idAtivo, idChamado, matGestor) " +
                                   "VALUES (?, 'Aberta', ?, ?, NULL, NULL, NULL, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, tipo);
                    ps.setString(2, prazo);
                    ps.setString(3, agora);
                    ps.setString(4, desc);
                    if (idAtivo != null) ps.setInt(5, idAtivo); else ps.setNull(5, Types.INTEGER);
                    if (idChamado != null) ps.setInt(6, idChamado); else ps.setNull(6, Types.INTEGER);
                    ps.setInt(7, matGestor);
                    ps.executeUpdate();
                    ResultSet keys = ps.getGeneratedKeys();
                    if (!keys.next()) throw new SQLException("Falha ao obter idOS.");
                    novoId = keys.getInt(1);
                }

                if (matTecnico != null) {
                    try (PreparedStatement psTec = conn.prepareStatement("INSERT INTO Tecnico_OS (idOS, matTecnico) VALUES (?, ?)")) {
                        psTec.setInt(1, novoId);
                        psTec.setInt(2, matTecnico);
                        psTec.executeUpdate();
                    }
                }

                if (idChamado != null) {
                    try (PreparedStatement psCh = conn.prepareStatement("UPDATE Chamado SET dataConChamado = ? WHERE idChamado = ?")) {
                        psCh.setString(1, agora);
                        psCh.setInt(2, idChamado);
                        psCh.executeUpdate();
                    }
                }

                conn.commit();
                Map<String, Object> resp = new LinkedHashMap<>();
                resp.put("idOS", novoId);
                resp.put("mensagem", "OS criada com sucesso.");
                return ResponseEntity.status(HttpStatus.CREATED).body(resp);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @PutMapping("/os/{idOS}")
    public ResponseEntity<?> modificarOs(@PathVariable int idOS, @RequestBody Map<String, Object> body) {
        String perfil = String.valueOf(body.getOrDefault("perfil", "")).toUpperCase().trim();
        String agora = LocalDateTime.now().format(SQL_DT);

        try (Connection conn = DataLoader.getConnection()) {
            if ("GESTOR".equals(perfil)) {
                String novoStatus = String.valueOf(body.get("statusOS")).trim();
                String novaDesc = String.valueOf(body.get("descricao")).trim();
                String novoPrazo = String.valueOf(body.get("prazoOS")).trim().replace("T", " ");
                if (novoPrazo.length() == 16) novoPrazo += ":00";
                String obs = body.get("observacoes") != null ? String.valueOf(body.get("observacoes")) : null;

                String sqlGestor = "UPDATE OrdemServico SET statusOS = ?, descricao = ?, prazoOS = ?, observacoes = ?, " +
                                   "dataConclusao = CASE WHEN ? = 'Concluída' AND dataConclusao IS NULL THEN ? ELSE dataConclusao END " +
                                   "WHERE idOS = ?";
                try (PreparedStatement ps = conn.prepareStatement(sqlGestor)) {
                    ps.setString(1, novoStatus);
                    ps.setString(2, novaDesc);
                    ps.setString(3, novoPrazo);
                    ps.setString(4, obs);
                    ps.setString(5, novoStatus);
                    ps.setString(6, agora);
                    ps.setInt(7, idOS);
                    ps.executeUpdate();
                }
                return ResponseEntity.ok(msgMap("OS atualizada pelo gestor."));
            } else if ("TECNICO".equals(perfil)) {
                int matTecnico = Integer.parseInt(String.valueOf(body.get("matTecnico")));
                try (PreparedStatement check = conn.prepareStatement("SELECT COUNT(*) FROM Tecnico_OS WHERE idOS = ? AND matTecnico = ?")) {
                    check.setInt(1, idOS);
                    check.setInt(2, matTecnico);
                    ResultSet r = check.executeQuery();
                    if (!r.next() || r.getInt(1) == 0) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erroMap("Técnico não vinculado a esta OS."));
                    }
                }

                String acao = String.valueOf(body.getOrDefault("acaoTecnico", "CHECKIN")).toUpperCase().trim();
                String obs = body.get("observacoes") != null ? String.valueOf(body.get("observacoes")) : "";

                if ("CONCLUIR".equals(acao)) {
                    String sqlConcluir = "UPDATE OrdemServico SET statusOS = 'Concluída', " +
                                         "dataCheckin = COALESCE(dataCheckin, ?), dataConclusao = ?, observacoes = ? WHERE idOS = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlConcluir)) {
                        ps.setString(1, agora);
                        ps.setString(2, agora);
                        ps.setString(3, obs);
                        ps.setInt(4, idOS);
                        ps.executeUpdate();
                    }
                } else {
                    String sqlCheckin = "UPDATE OrdemServico SET statusOS = 'Em Execução', " +
                                        "dataCheckin = COALESCE(dataCheckin, ?), observacoes = ? WHERE idOS = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlCheckin)) {
                        ps.setString(1, agora);
                        ps.setString(2, obs);
                        ps.setInt(3, idOS);
                        ps.executeUpdate();
                    }
                }
                return ResponseEntity.ok(msgMap("OS atualizada pelo técnico."));
            }

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erroMap("Perfil sem permissão para modificar OS."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @DeleteMapping("/os/{idOS}")
    public ResponseEntity<?> excluirOs(@PathVariable int idOS, @RequestParam String perfil) {
        if (!"GESTOR".equalsIgnoreCase(perfil)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(erroMap("Apenas GESTOR pode excluir OS."));
        }
        try (Connection conn = DataLoader.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM Tecnico_OS WHERE idOS = ?")) {
                    ps1.setInt(1, idOS);
                    ps1.executeUpdate();
                }
                try (PreparedStatement ps2 = conn.prepareStatement("DELETE FROM OrdemServico WHERE idOS = ?")) {
                    ps2.setInt(1, idOS);
                    ps2.executeUpdate();
                }
                conn.commit();
                return ResponseEntity.ok(msgMap("OS excluída com sucesso."));
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }

    @GetMapping("/consultas/pecas-status")
    public ResponseEntity<?> consultaPecas() {
        String sql = "SELECT pt.idTipo, pt.tipoPeca, pu.statusPeca, COUNT(pu.idUnidade) AS quantidade " +
                     "FROM PecaTipo pt, PecaUnidade pu " +
                     "WHERE pt.idTipo = pu.idTipo AND pu.statusPeca IN ('Disponível', 'Reservada') " +
                     "GROUP BY pt.idTipo, pt.tipoPeca, pu.statusPeca";
        List<Map<String, Object>> res = new ArrayList<>();
        try (Connection conn = DataLoader.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("idTipo", rs.getInt("idTipo"));
                item.put("tipoPeca", rs.getString("tipoPeca"));
                item.put("statusPeca", rs.getString("statusPeca"));
                item.put("quantidade", rs.getInt("quantidade"));
                res.add(item);
            }
            return ResponseEntity.ok(res);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(erroMap(e.getMessage()));
        }
    }
}