INSERT INTO tabela_tarifaria (nome, data_vigencia, ativo)
VALUES ('Tabela Tarifaria Padrao 2026', '2026-01-01', TRUE);

INSERT INTO categoria_tarifaria (tabela_id, categoria)
SELECT t.id, x.categoria
FROM tabela_tarifaria t
CROSS JOIN (VALUES ('INDUSTRIAL'), ('PARTICULAR'), ('COMERCIAL'), ('PUBLICO')) AS x(categoria)
WHERE t.nome = 'Tabela Tarifaria Padrao 2026';

INSERT INTO faixa_consumo (categoria_id, inicio, fim, valor_unitario)
SELECT c.id, f.inicio, f.fim, f.valor_unitario
FROM categoria_tarifaria c
JOIN tabela_tarifaria t ON t.id = c.tabela_id
JOIN (VALUES
    ('INDUSTRIAL', 0,  10,    1.00),
    ('INDUSTRIAL', 11, 20,    2.00),
    ('INDUSTRIAL', 21, 30,    3.00),
    ('INDUSTRIAL', 31, 99999, 4.00),
    ('PARTICULAR', 0,  10,    0.50),
    ('PARTICULAR', 11, 20,    1.00),
    ('PARTICULAR', 21, 30,    1.50),
    ('PARTICULAR', 31, 99999, 2.00),
    ('COMERCIAL',  0,  10,    2.50),
    ('COMERCIAL',  11, 20,    4.00),
    ('COMERCIAL',  21, 99999, 6.00),
    ('PUBLICO',    0,  50,    0.80),
    ('PUBLICO',    51, 99999, 1.50)
) AS f(categoria, inicio, fim, valor_unitario)
  ON f.categoria = c.categoria
WHERE t.nome = 'Tabela Tarifaria Padrao 2026';
