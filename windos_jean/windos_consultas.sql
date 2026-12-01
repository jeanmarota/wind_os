-- ============================================================================
-- PROJETO: WindOS - Sistema de Gestão de Manutenção
-- ARQUIVO 3: Enunciados e Consultas SQL
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. Quantidade de unidades de peças disponíveis e reservadas, por tipo de peça.
-- ----------------------------------------------------------------------------
SELECT 
    pt.idTipo,
    pt.tipoPeca,
    pu.statusPeca,
    COUNT(pu.idUnidade) AS quantidade
FROM PecaTipo pt, PecaUnidade pu
WHERE pt.idTipo = pu.idTipo
  AND pu.statusPeca IN ('Disponível', 'Reservada')
GROUP BY pt.idTipo, pt.tipoPeca, pu.statusPeca;

-- ----------------------------------------------------------------------------
-- 2. Valor total das peças movimentadas por ordem de serviço, somente para as OS
--    acima de 50.000.
-- ----------------------------------------------------------------------------
SELECT 
    os.idOS,
    os.descricao,
    SUM(pu.valor) AS valorTotalPecas
FROM OrdemServico os, MovPeca mp, MovPeca_Unidade mpu, PecaUnidade pu
WHERE os.idOS = mp.idOS
  AND mp.idMov = mpu.idMov
  AND mpu.idUnidade = pu.idUnidade
GROUP BY os.idOS, os.descricao
HAVING SUM(pu.valor) > 50000;

-- ----------------------------------------------------------------------------
-- 3. Tipos de peça mais caros.
-- ----------------------------------------------------------------------------
SELECT DISTINCT 
    pt.idTipo,
    pt.tipoPeca,
    pu.valor
FROM PecaTipo pt, PecaUnidade pu
WHERE pt.idTipo = pu.idTipo
   AND pu.valor >= ALL (
      SELECT valor FROM PecaUnidade
   );

-- ----------------------------------------------------------------------------
-- 4. Tipos de peças com valor acima da média.
-- ----------------------------------------------------------------------------
SELECT DISTINCT 
    pt.idTipo,
    pt.tipoPeca,
    pu.valor
FROM PecaTipo pt, PecaUnidade pu
WHERE pt.idTipo = pu.idTipo
  AND pu.valor > (
      SELECT AVG(valor) FROM PecaUnidade
  );

-- ----------------------------------------------------------------------------
-- 5. Técnico(s) que mais criaram chamados (em caso de empate, todos os empatados).
-- ----------------------------------------------------------------------------
SELECT 
    t.matTecnico,
    t.nomeTecnico,
    COUNT(c.idChamado) AS totalChamados
FROM Tecnico t, Chamado c
WHERE t.matTecnico = c.matTecnico
GROUP BY t.matTecnico, t.nomeTecnico
HAVING COUNT(c.idChamado) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(idChamado) AS total
        FROM Chamado
        WHERE matTecnico IS NOT NULL
        GROUP BY matTecnico
    ) AS q
)
ORDER BY totalChamados DESC, t.nomeTecnico ASC;

-- ----------------------------------------------------------------------------
-- 6. Técnico(s) com menos ordens de serviço concluídas (incluindo quem tem zero;
--    em caso de empate, todos os empatados).
-- ----------------------------------------------------------------------------
SELECT 
    t.matTecnico,
    t.nomeTecnico,
    COUNT(os.idOS) AS osConcluidas
FROM Tecnico t
LEFT JOIN Tecnico_OS tos ON t.matTecnico = tos.matTecnico
LEFT JOIN OrdemServico os ON tos.idOS = os.idOS AND os.statusOS = 'Concluída'
GROUP BY t.matTecnico, t.nomeTecnico
HAVING COUNT(os.idOS) = (
    SELECT MIN(q.total)
    FROM (
        SELECT COUNT(os2.idOS) AS total
        FROM Tecnico t2
        LEFT JOIN Tecnico_OS tos2 ON t2.matTecnico = tos2.matTecnico
        LEFT JOIN OrdemServico os2 ON tos2.idOS = os2.idOS AND os2.statusOS = 'Concluída'
        GROUP BY t2.matTecnico
    ) AS q
)
ORDER BY osConcluidas ASC, t.nomeTecnico ASC;

-- ----------------------------------------------------------------------------
-- 7. Gestor(es) com mais autorizações deferidas (em caso de empate, todos os
--    empatados).
-- ----------------------------------------------------------------------------
SELECT 
    g.matGestor,
    g.nomeGestor,
    COUNT(a.idAut) AS totalDeferidas
FROM Gestor g, Autorizacao a
WHERE g.matGestor = a.matGestor
  AND a.statusAut = 'Deferida'
GROUP BY g.matGestor, g.nomeGestor
HAVING COUNT(a.idAut) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(idAut) AS total
        FROM Autorizacao
        WHERE statusAut = 'Deferida'
        GROUP BY matGestor
    ) AS q
)
ORDER BY totalDeferidas DESC, g.nomeGestor ASC;

-- ----------------------------------------------------------------------------
-- 8. Quantidade de ordens de serviço, por cliente, para clientes com 3 ativos
--    ou menos.
-- ----------------------------------------------------------------------------
SELECT 
    c.cnpj,
    c.nomeEmpresa,
    COUNT(DISTINCT os.idOS) AS qtdOrdensServico
FROM Cliente c
LEFT JOIN Ativo a ON c.cnpj = a.cnpj
LEFT JOIN OrdemServico os ON a.idAtivo = os.idAtivo
GROUP BY c.cnpj, c.nomeEmpresa
HAVING COUNT(DISTINCT a.idAtivo) <= 3;

-- ----------------------------------------------------------------------------
-- 9. Clientes que nunca abriram chamado.
-- ----------------------------------------------------------------------------
SELECT 
    c.cnpj,
    c.nomeEmpresa
FROM Cliente c
WHERE c.cnpj NOT IN (
    SELECT ch.cnpj
    FROM Chamado ch
    WHERE ch.cnpj IS NOT NULL
);

-- ----------------------------------------------------------------------------
-- 10. Técnicos com ordens de serviço que possuem peças acima de 20.000.
-- ----------------------------------------------------------------------------
SELECT 
    t.matTecnico,
    t.nomeTecnico
FROM Tecnico t
WHERE t.matTecnico IN (
    SELECT tos.matTecnico
    FROM Tecnico_OS tos, MovPeca mp, MovPeca_Unidade mpu, PecaUnidade pu
    WHERE tos.idOS = mp.idOS
      AND mp.idMov = mpu.idMov
      AND mpu.idUnidade = pu.idUnidade
      AND pu.valor > 20000
);

-- ----------------------------------------------------------------------------
-- 11. Almoxarife(s) com mais movimentações de peças em ordens de serviço nos
--     últimos 5 anos (em caso de empate, todos os empatados).
-- ----------------------------------------------------------------------------
SELECT 
    al.matAlmoxarife,
    al.nomeAlmoxarife,
    COUNT(mp.idMov) AS totalMovimentacoesOS
FROM Almoxarife al, MovPeca mp
WHERE al.matAlmoxarife = mp.matAlmoxarife
  AND mp.idOS IS NOT NULL
  AND mp.dataMov >= '2021-11-17 00:00:00'
GROUP BY al.matAlmoxarife, al.nomeAlmoxarife
HAVING COUNT(mp.idMov) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(idMov) AS total
        FROM MovPeca
        WHERE idOS IS NOT NULL
          AND dataMov >= '2021-11-17 00:00:00'
        GROUP BY matAlmoxarife
    ) AS q
)
ORDER BY totalMovimentacoesOS DESC, al.nomeAlmoxarife ASC;

-- ----------------------------------------------------------------------------
-- 12. Fornecedor(es) que mais forneceram peças (em caso de empate, todos os
--     empatados).
-- ----------------------------------------------------------------------------
SELECT 
    f.cnpj,
    f.nomeEmpresa,
    COUNT(mpu.idUnidade) AS totalPecasFornecidas
FROM Fornecedor f, MovPeca mp, MovPeca_Unidade mpu
WHERE f.cnpj = mp.cnpj
  AND mp.idMov = mpu.idMov
GROUP BY f.cnpj, f.nomeEmpresa
HAVING COUNT(mpu.idUnidade) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(mpu2.idUnidade) AS total
        FROM MovPeca mp2, MovPeca_Unidade mpu2
        WHERE mp2.idMov = mpu2.idMov
          AND mp2.cnpj IS NOT NULL
        GROUP BY mp2.cnpj
    ) AS q
)
ORDER BY totalPecasFornecidas DESC, f.nomeEmpresa ASC;

-- ----------------------------------------------------------------------------
-- 13. Data(s) com mais finalizações de ordens de serviço (em caso de empate,
--     todas as datas empatadas).
-- ----------------------------------------------------------------------------
SELECT 
    DATE(dataConclusao) AS dataFinalizacao,
    COUNT(idOS) AS totalFinalizacoes
FROM OrdemServico
WHERE dataConclusao IS NOT NULL
GROUP BY DATE(dataConclusao)
HAVING COUNT(idOS) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(idOS) AS total
        FROM OrdemServico
        WHERE dataConclusao IS NOT NULL
        GROUP BY DATE(dataConclusao)
    ) AS q
)
ORDER BY totalFinalizacoes DESC, dataFinalizacao ASC;

-- ----------------------------------------------------------------------------
-- 14. Tempo médio (em dias) entre abertura e conclusão das OS, por tipo de
--     manutenção.
-- ----------------------------------------------------------------------------
SELECT 
    tipoManutencao,
    AVG(dataConclusao - dataAbertura) AS tempoMedio
FROM OrdemServico
WHERE dataConclusao IS NOT NULL
GROUP BY tipoManutencao;

-- ----------------------------------------------------------------------------
-- 15. Data(s) com menos finalizações de ordens de serviço (em caso de empate,
--     todas as datas empatadas).
-- ----------------------------------------------------------------------------
SELECT 
    DATE(dataConclusao) AS dataFinalizacao,
    COUNT(idOS) AS totalFinalizacoes
FROM OrdemServico
WHERE dataConclusao IS NOT NULL
GROUP BY DATE(dataConclusao)
HAVING COUNT(idOS) = (
    SELECT MIN(q.total)
    FROM (
        SELECT COUNT(idOS) AS total
        FROM OrdemServico
        WHERE dataConclusao IS NOT NULL
        GROUP BY DATE(dataConclusao)
    ) AS q
)
ORDER BY totalFinalizacoes ASC, dataFinalizacao ASC;

-- ----------------------------------------------------------------------------
-- 16. Ordens de serviço dos ativos que pertencem a clientes com mais de 2 ativos.
-- ----------------------------------------------------------------------------
SELECT 
    os.idOS,
    os.tipoManutencao,
    a.tipoAtivo,
    a.cnpj
FROM OrdemServico os, Ativo a
WHERE os.idAtivo = a.idAtivo
  AND a.cnpj IN (
      SELECT cnpj
      FROM Ativo
      GROUP BY cnpj
      HAVING COUNT(idAtivo) > 2
  )
ORDER BY os.idOS ASC;

-- ----------------------------------------------------------------------------
-- 17. Quantidade de unidades de peça não associadas a nenhuma ordem de serviço.
-- ----------------------------------------------------------------------------
SELECT 
    COUNT(pu.idUnidade) AS qtdPecasSemOS
FROM PecaUnidade pu
WHERE pu.idUnidade NOT IN (
    SELECT mpu.idUnidade
    FROM MovPeca_Unidade mpu, MovPeca mp
    WHERE mpu.idMov = mp.idMov
      AND mp.idOS IS NOT NULL
);

-- ----------------------------------------------------------------------------
-- 18. Tipo(s) de ativo com mais ordens de serviço sem nenhuma peça associada
--     (em caso de empate, todos os tipos empatados).
-- ----------------------------------------------------------------------------
SELECT 
    a.tipoAtivo,
    COUNT(os.idOS) AS qtdOSSemPeca
FROM Ativo a, OrdemServico os
WHERE a.idAtivo = os.idAtivo
  AND os.idOS NOT IN (
      SELECT mp.idOS
      FROM MovPeca mp
      WHERE mp.idOS IS NOT NULL
  )
GROUP BY a.tipoAtivo
HAVING COUNT(os.idOS) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(os2.idOS) AS total
        FROM Ativo a2, OrdemServico os2
        WHERE a2.idAtivo = os2.idAtivo
          AND os2.idOS NOT IN (
              SELECT mp2.idOS
              FROM MovPeca mp2
              WHERE mp2.idOS IS NOT NULL
          )
        GROUP BY a2.tipoAtivo
    ) AS q
)
ORDER BY qtdOSSemPeca DESC, a.tipoAtivo ASC;

-- ----------------------------------------------------------------------------
-- 19. Técnico(s) com mais ordens de serviço que tiveram peças indeferidas
-- ----------------------------------------------------------------------------
SELECT 
    t.matTecnico,
    t.nomeTecnico,
    COUNT(DISTINCT mp.idOS) AS qtdOSComPecaIndeferida
FROM Tecnico t, Tecnico_OS tos, MovPeca mp, MovPeca_Unidade mpu, Autorizacao aut
WHERE t.matTecnico = tos.matTecnico
  AND tos.idOS = mp.idOS
  AND mp.idMov = mpu.idMov
  AND mpu.idUnidade = aut.idUnidade
  AND aut.statusAut = 'Indeferida'
GROUP BY t.matTecnico, t.nomeTecnico
HAVING COUNT(DISTINCT mp.idOS) = (
    SELECT MAX(q.total)
    FROM (
        SELECT COUNT(DISTINCT mp2.idOS) AS total
        FROM Tecnico_OS tos2, MovPeca mp2, MovPeca_Unidade mpu2, Autorizacao aut2
        WHERE tos2.idOS = mp2.idOS
          AND mp2.idMov = mpu2.idMov
          AND mpu2.idUnidade = aut2.idUnidade
          AND aut2.statusAut = 'Indeferida'
        GROUP BY tos2.matTecnico
    ) AS q
)
ORDER BY qtdOSComPecaIndeferida DESC, t.nomeTecnico ASC;

-- ----------------------------------------------------------------------------
-- 20. Tipos de peça com valor maior que algum dos tipos movimentados na OS 1.
-- ----------------------------------------------------------------------------
SELECT DISTINCT 
    pt.idTipo,
    pt.tipoPeca,
    pu.valor
FROM PecaTipo pt, PecaUnidade pu
WHERE pt.idTipo = pu.idTipo
  AND pu.valor > ANY (
      SELECT pu2.valor
      FROM MovPeca mp, MovPeca_Unidade mpu, PecaUnidade pu2
      WHERE mp.idMov = mpu.idMov
        AND mpu.idUnidade = pu2.idUnidade
        AND mp.idOS = 1
  );
