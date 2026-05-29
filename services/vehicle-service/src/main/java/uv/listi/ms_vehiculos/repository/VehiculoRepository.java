package uv.listi.ms_vehiculos.repository;

import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import uv.listi.ms_vehiculos.dto.MarcaDTO;
import uv.listi.ms_vehiculos.dto.ModeloDTO;
import uv.listi.ms_vehiculos.pojo.Vehiculo;

public interface VehiculoRepository {

    String SELECT_BASE = """
            SELECT v.id_vehiculo AS idVehiculo,
                   v.id_usuario AS idUsuario,
                   v.id_modelo AS idModelo,
                   mo.nombre AS modelo,
                   ma.id_marca AS idMarca,
                   ma.nombre AS marca,
                   v.placa,
                   v.color,
                   v.anio,
                   v.descripcion,
                   v.activo,
                   v.creado_en AS creadoEn,
                   v.actualizado_en AS actualizadoEn
            FROM vehiculos v
            JOIN modelos mo ON mo.id_modelo = v.id_modelo
            JOIN marcas ma ON ma.id_marca = mo.id_marca
            """;

    @Select(SELECT_BASE + " WHERE v.id_usuario = #{idUsuario} ORDER BY v.id_vehiculo")
    List<Vehiculo> buscarPorUsuario(@Param("idUsuario") Integer idUsuario);

    @Select(SELECT_BASE + " WHERE v.id_vehiculo = #{idVehiculo}")
    Vehiculo buscarPorId(@Param("idVehiculo") Integer idVehiculo);

    @Select(SELECT_BASE + " WHERE UPPER(v.placa) = UPPER(#{placa})")
    Vehiculo buscarPorPlaca(@Param("placa") String placa);

    @Select("SELECT COUNT(*) FROM vehiculos WHERE UPPER(placa) = UPPER(#{placa})")
    int contarPorPlaca(@Param("placa") String placa);

    @Select("SELECT COUNT(*) FROM vehiculos WHERE UPPER(placa) = UPPER(#{placa}) AND id_vehiculo <> #{idVehiculo}")
    int contarPorPlacaExcluyendoId(@Param("placa") String placa, @Param("idVehiculo") Integer idVehiculo);

    @Select("SELECT COUNT(*) FROM vehiculos WHERE id_usuario = #{idUsuario} AND activo = TRUE")
    int contarActivosPorUsuario(@Param("idUsuario") Integer idUsuario);

    @Insert("""
            INSERT INTO vehiculos (id_usuario, id_modelo, placa, color, anio, descripcion, activo)
            VALUES (#{idUsuario}, #{idModelo}, #{placa}, #{color}, #{anio}, #{descripcion}, TRUE)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "idVehiculo", keyColumn = "id_vehiculo")
    int registrar(Vehiculo vehiculo);

    @Update("""
            UPDATE vehiculos
            SET id_modelo = #{idModelo},
                placa = #{placa},
                color = #{color},
                anio = #{anio},
                descripcion = #{descripcion}
            WHERE id_vehiculo = #{idVehiculo}
            """)
    int actualizar(Vehiculo vehiculo);

    @Update("UPDATE vehiculos SET activo = #{activo} WHERE id_vehiculo = #{idVehiculo}")
    int cambiarEstatus(@Param("idVehiculo") Integer idVehiculo, @Param("activo") Boolean activo);

    @Select("SELECT id_marca AS idMarca, nombre AS marca FROM marcas ORDER BY nombre")
    List<MarcaDTO> obtenerMarcas();

    @Select("""
            SELECT mo.id_modelo AS idModelo, mo.nombre AS modelo, ma.id_marca AS idMarca, ma.nombre AS marca
            FROM modelos mo
            JOIN marcas ma ON ma.id_marca = mo.id_marca
            ORDER BY ma.nombre, mo.nombre
            """)
    List<ModeloDTO> obtenerModelos();

    @Select("""
            SELECT mo.id_modelo AS idModelo, mo.nombre AS modelo, ma.id_marca AS idMarca, ma.nombre AS marca
            FROM modelos mo
            JOIN marcas ma ON ma.id_marca = mo.id_marca
            WHERE ma.id_marca = #{idMarca}
            ORDER BY ma.nombre, mo.nombre
            """)
    List<ModeloDTO> obtenerModelosPorMarca(@Param("idMarca") Integer idMarca);
}
