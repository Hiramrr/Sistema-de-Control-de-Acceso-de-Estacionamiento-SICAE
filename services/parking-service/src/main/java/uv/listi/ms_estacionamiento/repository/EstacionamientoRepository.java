package uv.listi.ms_estacionamiento.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import uv.listi.ms_estacionamiento.pojo.Espacio;
import uv.listi.ms_estacionamiento.pojo.Movimiento;

public interface EstacionamientoRepository {

    String SELECT_MOVIMIENTO = """
            SELECT m.id_movimiento AS idMovimiento,
                   m.id_usuario AS idUsuario,
                   m.clave_usuario AS claveUsuario,
                   m.id_vehiculo AS idVehiculo,
                   m.placa,
                   m.id_espacio AS idEspacio,
                   e.codigo AS espacio,
                   m.tarifa_hora AS tarifaHora,
                   m.tiempo_entrada AS tiempoEntrada,
                   m.tiempo_salida AS tiempoSalida,
                   m.minutos_estacionado AS minutosEstacionado,
                   m.horas_cobradas AS horasCobradas,
                   m.costo_total AS costoTotal,
                   m.creado_en AS creadoEn,
                   m.actualizado_en AS actualizadoEn
            FROM movimientos m
            JOIN espacios e ON e.id_espacio = m.id_espacio
            """;

    @Select("SELECT id_espacio AS idEspacio, codigo, ocupado, activo FROM espacios ORDER BY id_espacio")
    List<Espacio> obtenerEspacios();

    @Select("""
            SELECT id_espacio AS idEspacio, codigo, ocupado, activo
            FROM espacios
            WHERE activo = TRUE AND ocupado = FALSE
            ORDER BY id_espacio
            """)
    List<Espacio> obtenerEspaciosDisponibles();

    @Select("SELECT id_espacio AS idEspacio, codigo, ocupado, activo FROM espacios WHERE id_espacio = #{idEspacio}")
    Espacio buscarEspacio(@Param("idEspacio") Integer idEspacio);

    @Select("SELECT COUNT(*) FROM movimientos WHERE id_usuario = #{idUsuario} AND tiempo_salida IS NULL")
    int contarMovimientosAbiertosPorUsuario(@Param("idUsuario") Integer idUsuario);

    @Select(SELECT_MOVIMIENTO + " WHERE UPPER(m.placa) = UPPER(#{placa}) AND m.tiempo_salida IS NULL")
    Movimiento buscarAbiertoPorPlaca(@Param("placa") String placa);

    @Select(SELECT_MOVIMIENTO + " WHERE m.id_movimiento = #{idMovimiento}")
    Movimiento buscarMovimiento(@Param("idMovimiento") Integer idMovimiento);

    @Insert("""
            INSERT INTO movimientos (
                id_usuario, clave_usuario, id_vehiculo, placa, id_espacio, tarifa_hora, tiempo_entrada
            ) VALUES (
                #{idUsuario}, #{claveUsuario}, #{idVehiculo}, #{placa}, #{idEspacio}, #{tarifaHora}, #{tiempoEntrada}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "idMovimiento", keyColumn = "id_movimiento")
    int registrarEntrada(Movimiento movimiento);

    @Update("UPDATE espacios SET ocupado = #{ocupado} WHERE id_espacio = #{idEspacio}")
    int actualizarOcupado(@Param("idEspacio") Integer idEspacio, @Param("ocupado") Boolean ocupado);

    @Update("""
            UPDATE movimientos
            SET tiempo_salida = #{tiempoSalida},
                minutos_estacionado = #{minutosEstacionado},
                horas_cobradas = #{horasCobradas},
                costo_total = #{costoTotal}
            WHERE id_movimiento = #{idMovimiento}
            """)
    int registrarSalida(
            @Param("idMovimiento") Integer idMovimiento,
            @Param("tiempoSalida") LocalDateTime tiempoSalida,
            @Param("minutosEstacionado") Integer minutosEstacionado,
            @Param("horasCobradas") Integer horasCobradas,
            @Param("costoTotal") BigDecimal costoTotal);

    @Select(SELECT_MOVIMIENTO + " ORDER BY m.id_movimiento DESC")
    List<Movimiento> obtenerHistorial();

    @Select(SELECT_MOVIMIENTO + " WHERE UPPER(m.clave_usuario) = UPPER(#{claveUsuario}) ORDER BY m.id_movimiento DESC")
    List<Movimiento> obtenerHistorialPorClave(@Param("claveUsuario") String claveUsuario);

    @Select(SELECT_MOVIMIENTO + " WHERE UPPER(m.placa) = UPPER(#{placa}) ORDER BY m.id_movimiento DESC")
    List<Movimiento> obtenerHistorialPorPlaca(@Param("placa") String placa);

    @Select(SELECT_MOVIMIENTO + """
            WHERE UPPER(m.clave_usuario) = UPPER(#{claveUsuario})
              AND UPPER(m.placa) = UPPER(#{placa})
            ORDER BY m.id_movimiento DESC
            """)
    List<Movimiento> obtenerHistorialPorClaveYPlaca(@Param("claveUsuario") String claveUsuario, @Param("placa") String placa);
}
