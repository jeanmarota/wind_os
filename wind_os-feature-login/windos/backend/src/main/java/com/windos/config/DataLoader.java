package com.windos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

@Configuration
public class DataLoader {

    private static String jdbcUrl = "jdbc:mysql://localhost:3306/windosdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo";
    private static String jdbcUser = "jean";
    private static String jdbcPass = "123456";

    public DataLoader(
            @Value("${db.url:jdbc:mysql://localhost:3306/windosdb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo}") String url,
            @Value("${db.username:jean}") String user,
            @Value("${db.password:123456}") String pass) {
        jdbcUrl = url;
        jdbcUser = user;
        jdbcPass = pass;
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(jdbcUrl, jdbcUser, jdbcPass);
    }

    @Bean
    CommandLineRunner initDatabase() {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            try (Connection conn = getConnection();
                 Statement st = conn.createStatement()) {

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Cliente (
                        cnpj VARCHAR(18) PRIMARY KEY,
                        nomeEmpresa VARCHAR(120) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        senha VARCHAR(255) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Tecnico (
                        matTecnico INT PRIMARY KEY,
                        nomeTecnico VARCHAR(120) NOT NULL,
                        especialidade VARCHAR(80) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        senha VARCHAR(255) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Gestor (
                        matGestor INT PRIMARY KEY,
                        nomeGestor VARCHAR(120) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        senha VARCHAR(255) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Almoxarife (
                        matAlmoxarife INT PRIMARY KEY,
                        nomeAlmoxarife VARCHAR(120) NOT NULL,
                        email VARCHAR(120) NOT NULL UNIQUE,
                        senha VARCHAR(255) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Fornecedor (
                        cnpj VARCHAR(18) PRIMARY KEY,
                        nomeEmpresa VARCHAR(120) NOT NULL,
                        telefone VARCHAR(20) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Ativo (
                        idAtivo INT AUTO_INCREMENT PRIMARY KEY,
                        statusManutencao VARCHAR(40) NOT NULL,
                        localizacao VARCHAR(120) NOT NULL,
                        tipoAtivo VARCHAR(80) NOT NULL,
                        cnpj VARCHAR(18) NOT NULL,
                        CONSTRAINT fk_ativo_cliente FOREIGN KEY (cnpj) REFERENCES Cliente(cnpj)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Chamado (
                        idChamado INT AUTO_INCREMENT PRIMARY KEY,
                        descChamado TEXT NOT NULL,
                        dataAbChamado DATETIME NOT NULL,
                        dataConChamado DATETIME NULL,
                        cnpj VARCHAR(18) NULL,
                        idAtivo INT NULL,
                        matTecnico INT NULL,
                        CONSTRAINT fk_chamado_cliente FOREIGN KEY (cnpj) REFERENCES Cliente(cnpj),
                        CONSTRAINT fk_chamado_ativo FOREIGN KEY (idAtivo) REFERENCES Ativo(idAtivo),
                        CONSTRAINT fk_chamado_tecnico FOREIGN KEY (matTecnico) REFERENCES Tecnico(matTecnico)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS OrdemServico (
                        idOS INT AUTO_INCREMENT PRIMARY KEY,
                        tipoManutencao VARCHAR(40) NOT NULL,
                        statusOS VARCHAR(40) NOT NULL,
                        prazoOS DATETIME NOT NULL,
                        dataAbertura DATETIME NOT NULL,
                        dataConclusao DATETIME NULL,
                        dataCheckin DATETIME NULL,
                        observacoes TEXT NULL,
                        descricao TEXT NOT NULL,
                        idAtivo INT NULL,
                        idChamado INT UNIQUE NULL,
                        matGestor INT NOT NULL,
                        CONSTRAINT fk_os_ativo FOREIGN KEY (idAtivo) REFERENCES Ativo(idAtivo),
                        CONSTRAINT fk_os_chamado FOREIGN KEY (idChamado) REFERENCES Chamado(idChamado),
                        CONSTRAINT fk_os_gestor FOREIGN KEY (matGestor) REFERENCES Gestor(matGestor)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Tecnico_OS (
                        idOS INT NOT NULL,
                        matTecnico INT NOT NULL,
                        PRIMARY KEY (idOS, matTecnico),
                        CONSTRAINT fk_tecos_os FOREIGN KEY (idOS) REFERENCES OrdemServico(idOS),
                        CONSTRAINT fk_tecos_tecnico FOREIGN KEY (matTecnico) REFERENCES Tecnico(matTecnico)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS PecaTipo (
                        idTipo INT AUTO_INCREMENT PRIMARY KEY,
                        tipoPeca VARCHAR(100) NOT NULL
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS PecaUnidade (
                        idUnidade INT AUTO_INCREMENT PRIMARY KEY,
                        nomeUnidade VARCHAR(100) NOT NULL,
                        statusPeca VARCHAR(40) NOT NULL,
                        observacoes TEXT NULL,
                        dataFabricacao DATE NOT NULL,
                        valor DECIMAL(12, 2) NOT NULL,
                        idTipo INT NOT NULL,
                        CONSTRAINT fk_pecaunidade_tipo FOREIGN KEY (idTipo) REFERENCES PecaTipo(idTipo)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS Autorizacao (
                        idAut INT AUTO_INCREMENT PRIMARY KEY,
                        statusAut VARCHAR(30) NOT NULL,
                        dataEnt DATETIME NOT NULL,
                        dataCon DATETIME NULL,
                        justificativa TEXT NULL,
                        matGestor INT NOT NULL,
                        idUnidade INT UNIQUE NOT NULL,
                        CONSTRAINT fk_aut_gestor FOREIGN KEY (matGestor) REFERENCES Gestor(matGestor),
                        CONSTRAINT fk_aut_unidade FOREIGN KEY (idUnidade) REFERENCES PecaUnidade(idUnidade)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS MovPeca (
                        idMov INT AUTO_INCREMENT PRIMARY KEY,
                        tipoMov VARCHAR(30) NOT NULL,
                        dataMov DATETIME NOT NULL,
                        idOS INT NULL,
                        cnpj VARCHAR(18) NULL,
                        matAlmoxarife INT NOT NULL,
                        CONSTRAINT fk_mov_os FOREIGN KEY (idOS) REFERENCES OrdemServico(idOS),
                        CONSTRAINT fk_mov_fornecedor FOREIGN KEY (cnpj) REFERENCES Fornecedor(cnpj),
                        CONSTRAINT fk_mov_almoxarife FOREIGN KEY (matAlmoxarife) REFERENCES Almoxarife(matAlmoxarife)
                    )
                """);

                st.execute("""
                    CREATE TABLE IF NOT EXISTS MovPeca_Unidade (
                        idMov INT NOT NULL,
                        idUnidade INT NOT NULL,
                        PRIMARY KEY (idMov, idUnidade),
                        CONSTRAINT fk_movuni_mov FOREIGN KEY (idMov) REFERENCES MovPeca(idMov),
                        CONSTRAINT fk_movuni_unidade FOREIGN KEY (idUnidade) REFERENCES PecaUnidade(idUnidade)
                    )
                """);

                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Gestor")) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return;
                    }
                }

                inserirCliente(conn, encoder, "11.111.111/0001-11", "Potiguar Energia Eólica S.A.", "contato@potiguareolica.com.br", "cli111");
                inserirCliente(conn, encoder, "22.222.222/0001-22", "Norte Indústria Têxtil Ltda", "manutencao@nortetextil.com.br", "cli222");
                inserirCliente(conn, encoder, "33.333.333/0001-33", "Dunas Logística e Transporte", "operacoes@dunaslog.com.br", "cli333");
                inserirCliente(conn, encoder, "44.444.444/0001-44", "Sol Nascente Agroindústria", "suporte@solnascenteagro.com.br", "cli444");

                inserirTecnico(conn, encoder, 101, "Carlos Eduardo Lima", "Eletromecânica", "carlos.lima@windos.com.br", "tec101");
                inserirTecnico(conn, encoder, 102, "Mariana Souza Costa", "Automação Industrial", "mariana.costa@windos.com.br", "tec102");
                inserirTecnico(conn, encoder, 103, "Rafael Alves Pereira", "Hidráulica e Pneumática", "rafael.pereira@windos.com.br", "tec103");
                inserirTecnico(conn, encoder, 104, "Beatriz Nunes Rocha", "Eletrônica de Potência", "beatriz.rocha@windos.com.br", "tec104");

                inserirGestor(conn, encoder, 201, "Fernanda Oliveira", "fernanda.oliveira@windos.com.br", "gest201");
                inserirGestor(conn, encoder, 202, "Roberto Vasconcelos", "roberto.vasconcelos@windos.com.br", "gest202");

                inserirAlmoxarife(conn, encoder, 301, "João Pedro Santos", "joao.santos@windos.com.br", "alm301");
                inserirAlmoxarife(conn, encoder, 302, "Luciana Martins", "luciana.martins@windos.com.br", "alm302");

                st.executeUpdate("""
                    INSERT INTO Ativo (idAtivo, statusManutencao, localizacao, tipoAtivo, cnpj) VALUES
                    (1, 'Em Manutenção', 'Parque Eólico Serra do Mel - Torre 01', 'Aerogerador', '11.111.111/0001-11'),
                    (2, 'Operacional',   'Parque Eólico Serra do Mel - Torre 02', 'Aerogerador', '11.111.111/0001-11'),
                    (3, 'Operacional',   'Subestação Principal - Natal',          'Transformador', '11.111.111/0001-11'),
                    (4, 'Em Manutenção', 'Galpão Industrial B - Macaíba',         'Compressor Industrial', '22.222.222/0001-22'),
                    (5, 'Operacional',   'Galpão Industrial A - Macaíba',         'Tear Automático', '22.222.222/0001-22'),
                    (6, 'Operacional',   'Centro de Distribuição - Parnamirim',   'Empilhadeira Elétrica', '33.333.333/0001-33'),
                    (7, 'Operacional',   'Fazenda Experimental - Mossoró',        'Bomba Hidráulica', '44.444.444/0001-44')
                """);

                st.executeUpdate("""
                    INSERT INTO Chamado (idChamado, descChamado, dataAbChamado, dataConChamado, cnpj, idAtivo, matTecnico) VALUES
                    (1, 'Vibração excessiva na caixa multiplicadora do aerogerador', '2023-10-01 08:30:00', '2023-10-01 10:00:00', '11.111.111/0001-11', 1, 101),
                    (2, 'Queda de pressão na linha principal do compressor',          '2023-10-05 09:00:00', '2023-10-05 11:15:00', '22.222.222/0001-22', 4, 101),
                    (3, 'Falha no inversor de frequência da empilhadeira',            '2025-02-10 14:00:00', '2025-02-10 16:00:00', '33.333.333/0001-33', 6, 102),
                    (4, 'Superaquecimento no transformador auxiliar',                 '2025-03-12 07:45:00', NULL,                  '11.111.111/0001-11', 3, NULL),
                    (5, 'Verificação técnica interna de rotina na subestação',        '2025-04-01 08:00:00', NULL,                  NULL,                 NULL, 101)
                """);

                st.executeUpdate("""
                    INSERT INTO OrdemServico (idOS, tipoManutencao, statusOS, prazoOS, dataAbertura, dataConclusao, dataCheckin, observacoes, descricao, idAtivo, idChamado, matGestor) VALUES
                    (1, 'Corretiva',  'Concluída',    '2023-10-12 18:00:00', '2023-10-01 10:00:00', '2023-10-10 16:30:00', '2023-10-02 08:00:00', 'Substituição do rolamento e caixa principal.', 'Manutenção corretiva no Aerogerador Torre 01', 1, 1, 201),
                    (2, 'Corretiva',  'Concluída',    '2023-10-12 18:00:00', '2023-10-05 11:15:00', '2023-10-10 17:45:00', '2023-10-06 09:00:00', 'Troca de válvulas e sensor.', 'Reparo no Compressor Industrial B', 4, 2, 201),
                    (3, 'Corretiva',  'Concluída',    '2025-02-15 18:00:00', '2025-02-10 16:00:00', '2025-02-14 15:00:00', '2025-02-11 08:30:00', 'Substituição do módulo inversor.', 'Manutenção na Empilhadeira Elétrica', 6, 3, 202),
                    (4, 'Preventiva', 'Concluída',    '2025-04-20 18:00:00', '2025-04-15 08:00:00', '2025-04-17 12:00:00', '2025-04-15 09:00:00', NULL, 'Preventiva no Aerogerador Torre 02', 2, NULL, 201),
                    (5, 'Preventiva', 'Em Execução',  '2026-11-25 18:00:00', '2026-11-10 08:00:00', NULL,                  NULL,                  'Aguardando liberação de peça de alto valor.', 'Revisão geral do Tear Automático', 5, NULL, 202),
                    (6, 'Preventiva', 'Aberta',       '2026-12-05 18:00:00', '2026-11-15 09:00:00', NULL,                  NULL,                  NULL, 'Inspeção geral de bancada sem ativo específico', NULL, NULL, 201)
                """);

                st.executeUpdate("""
                    INSERT INTO Tecnico_OS (idOS, matTecnico) VALUES
                    (1, 101), (1, 102), (2, 101), (2, 103), (3, 102), (4, 103), (5, 104)
                """);

                st.executeUpdate("""
                    INSERT INTO PecaTipo (idTipo, tipoPeca) VALUES
                    (1, 'Caixa Multiplicadora Eólica'),
                    (2, 'Módulo Inversor de Frequência'),
                    (3, 'Válvula Reguladora de Pressão'),
                    (4, 'Sensor de Temperatura PT100')
                """);

                st.executeUpdate("""
                    INSERT INTO PecaUnidade (idUnidade, nomeUnidade, statusPeca, observacoes, dataFabricacao, valor, idTipo) VALUES
                    (1, 'CM-EOL-001', 'Utilizada',  'Aplicada na OS 1',    '2023-01-15', 45000.00, 1),
                    (2, 'CM-EOL-002', 'Disponível', 'Em estoque central',  '2024-05-10', 48000.00, 1),
                    (3, 'INV-FRQ-01', 'Utilizada',  'Aplicada na OS 1',    '2023-03-20', 12000.00, 2),
                    (4, 'INV-FRQ-02', 'Utilizada',  'Aplicada na OS 3',    '2024-08-12', 22000.00, 2),
                    (5, 'INV-FRQ-03', 'Reservada',  'Reservada para OS 5', '2025-01-10', 23500.00, 2),
                    (6, 'VLV-PRS-01', 'Utilizada',  'Aplicada na OS 2',    '2023-06-05',  3500.00, 3),
                    (7, 'VLV-PRS-02', 'Disponível', NULL,                  '2025-02-18',  3800.00, 3),
                    (8, 'SNS-TMP-01', 'Disponível', 'Estoque mínimo',      '2025-03-01',   850.00, 4),
                    (9, 'SNS-TMP-02', 'Reservada',  NULL,                  '2025-03-01',   850.00, 4)
                """);

                st.executeUpdate("""
                    INSERT INTO Autorizacao (idAut, statusAut, dataEnt, dataCon, justificativa, matGestor, idUnidade) VALUES
                    (1, 'Deferida',   '2023-10-01 11:00:00', '2023-10-01 14:00:00', 'Peça crítica indispensável para retomada da geração.', 201, 1),
                    (2, 'Deferida',   '2025-02-10 16:30:00', '2025-02-10 17:15:00', 'Dentro do orçamento previsto para o contrato.',          201, 4),
                    (3, 'Indeferida', '2023-10-05 12:00:00', '2023-10-05 15:00:00', 'Solicitação duplicada; utilizar unidade já alocada.',   202, 6),
                    (4, 'Deferida',   '2026-11-11 09:00:00', '2026-11-11 11:30:00', 'Aprovado para manutenção preventiva.',                  202, 5),
                    (5, 'Pendente',   '2026-11-15 10:00:00', NULL,                  NULL,                                                   201, 2)
                """);

                st.executeUpdate("""
                    INSERT INTO Fornecedor (cnpj, nomeEmpresa, telefone) VALUES
                    ('55.555.555/0001-55', 'Nordeste Peças Industriais S.A.', '(84) 3211-4400'),
                    ('66.666.666/0001-66', 'TechComponentes Brasil Ltda',     '(84) 3222-8899')
                """);

                st.executeUpdate("""
                    INSERT INTO MovPeca (idMov, tipoMov, dataMov, idOS, cnpj, matAlmoxarife) VALUES
                    (1, 'Entrada', '2023-08-10 09:00:00', NULL, '55.555.555/0001-55', 301),
                    (2, 'Saída',   '2023-10-02 07:30:00', 1,    NULL,                 301),
                    (3, 'Saída',   '2023-10-06 08:00:00', 2,    NULL,                 302),
                    (4, 'Entrada', '2024-09-01 10:00:00', NULL, '66.666.666/0001-66', 301),
                    (5, 'Saída',   '2025-02-11 08:00:00', 3,    NULL,                 301),
                    (6, 'Entrada', '2025-04-02 14:20:00', NULL, '55.555.555/0001-55', 302)
                """);

                st.executeUpdate("""
                    INSERT INTO MovPeca_Unidade (idMov, idUnidade) VALUES
                    (1, 1), (1, 2), (1, 3), (2, 1), (2, 3), (3, 6),
                    (4, 4), (4, 5), (5, 4), (6, 7), (6, 8), (6, 9)
                """);
            }
        };
    }

    private void inserirCliente(Connection conn, BCryptPasswordEncoder enc, String cnpj, String nome, String email, String senha) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Cliente (cnpj, nomeEmpresa, email, senha) VALUES (?, ?, ?, ?)")) {
            ps.setString(1, cnpj);
            ps.setString(2, nome);
            ps.setString(3, email);
            ps.setString(4, enc.encode(senha));
            ps.executeUpdate();
        }
    }

    private void inserirTecnico(Connection conn, BCryptPasswordEncoder enc, int mat, String nome, String esp, String email, String senha) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Tecnico (matTecnico, nomeTecnico, especialidade, email, senha) VALUES (?, ?, ?, ?, ?)")) {
            ps.setInt(1, mat);
            ps.setString(2, nome);
            ps.setString(3, esp);
            ps.setString(4, email);
            ps.setString(5, enc.encode(senha));
            ps.executeUpdate();
        }
    }

    private void inserirGestor(Connection conn, BCryptPasswordEncoder enc, int mat, String nome, String email, String senha) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Gestor (matGestor, nomeGestor, email, senha) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, mat);
            ps.setString(2, nome);
            ps.setString(3, email);
            ps.setString(4, enc.encode(senha));
            ps.executeUpdate();
        }
    }

    private void inserirAlmoxarife(Connection conn, BCryptPasswordEncoder enc, int mat, String nome, String email, String senha) throws Exception {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO Almoxarife (matAlmoxarife, nomeAlmoxarife, email, senha) VALUES (?, ?, ?, ?)")) {
            ps.setInt(1, mat);
            ps.setString(2, nome);
            ps.setString(3, email);
            ps.setString(4, enc.encode(senha));
            ps.executeUpdate();
        }
    }
}