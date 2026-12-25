/*=======
USUARIO PRY2205_EFT_DES
CASO 2: informe del cobro mensual
=====*/

CREATE TABLE COBRO_MENSUAL_TARJETA
(fecha_proceso              NUMBER(6)    NOT NULL,
 nro_tarjeta                NUMBER(30)   NOT NULL,
 run_cliente                VARCHAR2(12) NOT NULL,
 nombre_cliente             VARCHAR2(50) NOT NULL,
 cupo_total_asignado        NUMBER(10)   NOT NULL,
 cupo_disponible_antes_pago NUMBER(10)   NOT NULL,
 valor_pago_mes             NUMBER(10)   NOT NULL,
 saldo_pago_mes_ant         NUMBER(15)   NOT NULL,
 valor_total_pagar_mes      NUMBER(15)   NOT NULL,
 cupo_disponible_dp_pago    NUMBER(10)   NOT NULL,
 fecha_ultimo_pago          DATE         NOT NULL,
 CONSTRAINT PK_COBRO_MENSUAL_TARJETA PRIMARY KEY (fecha_proceso, nro_tarjeta));

--parametro del proceso

VARIABLE b_periodo VARCHAR2(6)
EXEC :b_periodo:= '202403'

INSERT INTO COBRO_MENSUAL_TARJETA
SELECT q.fecha_proceso,
       q.nro_tarjeta,
       q.run_cliente,
       q.nombre_cliente,
       q.cupo_total_asignado,
       q.cupo_disp_antes,
       q.valor_pago_mes,
       q.saldo_ant,
       q.valor_pago_mes + q.saldo_ant,
       q.cupo_disp_antes + q.valor_pago_mes,
       q.fecha_ultimo_pago
FROM (SELECT TO_NUMBER(:b_periodo)
fecha_proceso,
             t.nro_tarjeta                                        AS nro_tarjeta,
             TO_CHAR(c.numrun) || '-' || c.dvrun                  AS run_cliente,
             TRIM(c.pnombre) || ' ' || TRIM(c.appaterno)          AS nombre_cliente,
             t.cupo_compra + t.cupo_super_avance                  AS cupo_total_asignado,
             t.cupo_disp_compra + t.cupo_disp_sp_avance           AS cupo_disp_antes,
             ROUND(cu.valor_mes)                                  AS valor_pago_mes,
             ROUND(NVL(pg.saldo, 0))                              AS saldo_ant,
             cu.fecha_ultimo                                      AS fecha_ultimo_pago
      FROM SYN_TARJETA t
      JOIN SYN_CLIENTE c
        ON c.numrun = t.numrun
      JOIN (SELECT nro_tarjeta,
                   SUM(CASE WHEN fecha_venc_cuota >= TO_DATE(:b_periodo, 'YYYYMM')


                             AND fecha_venc_cuota <  ADD_MONTHS(TO_DATE(:b_periodo, 'YYYYMM'), 1)
                            THEN valor_cuota ELSE 0 END) AS valor_mes,
                   MAX(fecha_venc_cuota)                 AS fecha_ultimo
            FROM SYN_CUOTA
            GROUP BY nro_tarjeta) cu
        ON cu.nro_tarjeta = t.nro_tarjeta
       AND cu.valor_mes > 0
      LEFT JOIN (SELECT nro_tarjeta, SUM(saldo_por_pagar) AS saldo
                 FROM SYN_PAGO_MENSUAL
                 WHERE fecha_vencimiento >= TO_DATE(:b_periodo, 'YYYYMM')
                   AND fecha_vencimiento <  ADD_MONTHS(TO_DATE(:b_periodo, 'YYYYMM'), 1)
                 GROUP BY nro_tarjeta) pg
        ON pg.nro_tarjeta = t.nro_tarjeta) q
ORDER BY q.fecha_proceso, q.valor_pago_mes + q.saldo_ant;

COMMIT;
SELECT * FROM COBRO_MENSUAL_TARJETA ORDER BY fecha_proceso, valor_total_pagar_mes;

GRANT SELECT ON COBRO_MENSUAL_TARJETA TO PRY2205_EFT_CON;



