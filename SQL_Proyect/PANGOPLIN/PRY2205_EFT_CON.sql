/* ====
Usuario: PRY2205_EFT_CON
ejecucion de los informes (caso 2 y caso 3)
======*/

SHOW USER 

--sinonimo privado hacia la tabla del caso 2
CREATE SYNONYM COBRO_MENSUAL FOR PRY2205_EFT_DES.COBRO_MENSUAL_TARJETA;

SELECT *FROM COBRO_MENSUAL ORDER BY fecha_proceso, valor_total_pagar_mes;
SELECT *FROM SYN_VW_INFO_CLIENTE ORDER BY nro;
