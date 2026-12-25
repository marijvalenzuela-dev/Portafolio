/*==============================================================================
Semana 9 : Evaluacion, final transversal - PANGOPLIN
==============================================================================*/

--CREACION DE USUARIO 
CREATE USER PRY2205_EFT IDENTIFIED BY "Segura.Eft2024x"
  DEFAULT TABLESPACE DATA TEMPORARY TABLESPACE TEMP QUOTA 10M ON DATA;
CREATE USER PRY2205_EFT_DES IDENTIFIED BY "Segura.Des2024x"
 DEFAULT TABLESPACE DATA TEMPORARY TABLESPACE TEMP QUOTA 10M ON DATA;
 CREATE USER PRY2205_EFT_CON IDENTIFIED BY "Segura.Con2024x"
  DEFAULT TABLESPACE DATA TEMPORARY TABLESPACE TEMP QUOTA 10M ON DATA;

CREATE ROLE PRY2205_ROL_D;
CREATE ROLE PRY2205_ROL_C;

GRANT CREATE SESSION, CREATE TABLE, CREATE VIEW, CREATE SEQUENCE, 
      CREATE SYNONYM, CREATE PUBLIC SYNONYM TO PRY2205_EFT;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE TRIGGER TO PRY2205_EFT_DES;
GRANT CREATE SESSION, CREATE SYNONYM TO PRY2205_EFT_CON;

GRANT PRY2205_ROL_D TO PRY2205_EFT_DES;
GRANT PRY2205_ROL_C TO PRY2205_EFT_CON;

SELECT owner, table_name
FROM dba_tables
WHERE table_name IN ('CLIENTE','TARJETA_CLIENTE','COBRO_MENSUAL_TARJETA')
ORDER BY owner, table_name;

/*==============================================================================
USUARIO PRY2205_3FT 
CASO 1 :SINONIMOS Y PERMISOS A ROLES 
==============================================================================*/
SHOW USER
--sinonimos publicos
CREATE PUBLIC SYNONYM SYN_CLIENTE FOR PRY2205_EFT.CLIENTE;
CREATE PUBLIC SYNONYM SYN_TARJETA FOR PRY2205_EFT.TARJETA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_PAGO_MENSUAL FOR PRY2205_EFT.PAGO_MENSUAL_TARJETA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_TRANSACCION FOR PRY2205_EFT.TRANSACCION_CLIENTE_TARJERA_CLIENTE;
CREATE PUBLIC SYNONYM SYN_CUOTA FOR PRY2205_EFT.CUOTA_TRANSAC_TARJETA_CLIENTE;

--SINONIMOS PRIVADOS

CREATE SYNONYM SYN_TIPO_CLIENTE FOR TIPO_CLIENTE;
CREATE SYNONYM SYN_PROFESION FOR PROFESION_OFICIO;
CREATE SYNONYM SYN_COMUNA FOR COMUNA;
CREATE SYNONYM SYN_REGION FOR REGION;

--minimo privilegio :permisos al ROL_D 
GRANT SELECT ON CLIENTE     TO PRY2205_ROL_D;
GRANT SELECT ON TARJETA_CLIENTE TO PRY2205_ROL_D;
GRANT SELECT ON PAGO_MENSUAL_TARJETA_CLIENTE  TO PRY2205_ROL_D;
GRANT SELECT ON TRANSACCION_TARJETA_CLIENTE TO PRY2205_ROL_D;
GRANT SELECT ON CUOTA_TRANSAC_TARJETA_CLIENTE TO PRY2205_ROL_D;


/*==============================================================================
USUARIO PRY2205_EFT_DES
CASO 2: informe del cobro mensual
==============================================================================*/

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

/*==============================================================================
USUARIO PRY2205_EFT
CASO3.1 - vistas de lectura
==============================================================================*/

CREATE OR REPLACE VIEW VW_INFO_CLIENTE_COMPLETA AS
SELECT ROW_NUMBER() OVER (ORDER BY c.numrun)                                   AS nro,
       TO_CHAR(c.numrun, 'FM999G999G999', 'NLS_NUMERIC_CHARACTERS='',.''')
         || '-' || c.dvrun                                                     AS run_cliente,
       INITCAP(TRIM(c.pnombre)) || ' ' || INITCAP(TRIM(c.appaterno))           AS nombre_cliente,
       tc.nombre_tipo_cliente                                                  AS nombre_tipo_cliente,
       NVL(p.nombre_prof_ofic, 'SIN PROFESION')                                AS profesion,
       co.nombre_comuna                                                        AS nombre_comuna,
       r.nombre_region                                                         AS nombre_region,
       CASE WHEN c.cod_tipo_cliente BETWEEN 10 AND 20 THEN 'ALTO INGRESO'
            WHEN c.cod_tipo_cliente = 30               THEN 'MEDIO INGRESO'
            ELSE 'BAJO INGRESO' END                                            AS segmento_ingreso,
       tj.nro_tarjeta                                                          AS numero_tarjeta
FROM SYN_CLIENTE c
JOIN SYN_TIPO_CLIENTE tc ON tc.cod_tipo_cliente = c.cod_tipo_cliente
LEFT JOIN SYN_PROFESION p ON p.cod_prof_ofic = c.cod_prof_ofic
JOIN SYN_COMUNA co ON co.cod_region = c.cod_region
                  AND co.cod_provincia = c.cod_provincia
                  AND co.cod_comuna = c.cod_comuna
JOIN SYN_REGION r ON r.cod_region = c.cod_region
LEFT JOIN (SELECT numrun, MIN(nro_tarjeta) AS nro_tarjeta
           FROM SYN_TARJETA
           GROUP BY numrun) tj ON tj.numrun = c.numrun
ORDER BY nro;

/*==============================================================================
Usuario: PRY2205_EFT 
caso 3.2 - plan de ejecucion e indices
==============================================================================*/


SHOW USER 

EXPLAIN PLAN FOR SELECT * FROM VW_INFO_CLIENTE_COMPLETA;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY);

--INDICES
CREATE INDEX IDX_TARJETA_NUMRUN_NRO ON TARJETA_CLIENTE (NUMRUN, NRO_TARJETA);
CREATE INDEX IDX_CLIENTE_TIPO       ON CLIENTE (COD_TIPO_CLIENTE);
CREATE INDEX IDX_CLIENTE_PROFESION  ON CLIENTE (COD_PROF_OFIC);

EXPLAIN PLAN FOR SELECT * FROM VW_INFO_CLIENTE_COMPLETA;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY);


/* =============================================================================
Usuario: PRY2205_EFT_CON
ejecucion de los informes (caso 2 y caso 3)
==============================================================================*/

SHOW USER 

--sinonimo privado hacia la tabla del caso 2
CREATE SYNONYM COBRO_MENSUAL FOR PRY2205_EFT_DES.COBRO_MENSUAL_TARJETA;

SELECT *FROM COBRO_MENSUAL ORDER BY fecha_proceso, valor_total_pagar_mes;
SELECT *FROM SYN_VW_INFO_CLIENTE ORDER BY nro;





