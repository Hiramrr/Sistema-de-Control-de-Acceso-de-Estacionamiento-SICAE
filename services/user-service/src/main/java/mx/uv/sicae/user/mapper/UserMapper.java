package mx.uv.sicae.user.mapper;

import mx.uv.sicae.user.model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface UserMapper {
  String BASE_SELECT = """
      SELECT u.id_usuario, u.id_rol, u.id_tipo_usuario, u.id_programa_educativo,
             u.nombre, u.apellido_paterno, u.apellido_materno, u.usuario,
             u.password_hash, u.correo, u.telefono, u.clave_usuario, u.activo,
             u.creado_en, u.actualizado_en,
             r.nombre AS rol, tu.nombre AS tipo_usuario, pe.nombre AS programa_educativo
      FROM usuarios u
      JOIN roles r ON r.id_rol = u.id_rol
      JOIN tipos_usuario tu ON tu.id_tipo_usuario = u.id_tipo_usuario
      JOIN programas_educativos pe ON pe.id_programa_educativo = u.id_programa_educativo
      """;

  @Select(BASE_SELECT + " WHERE LOWER(u.usuario) = LOWER(#{usuario})")
  User findByUsername(@Param("usuario") String usuario);

  @Select(BASE_SELECT + " WHERE u.id_usuario = #{idUsuario}")
  User findById(@Param("idUsuario") Integer idUsuario);

  @Select(BASE_SELECT + " WHERE UPPER(u.clave_usuario) = UPPER(#{claveUsuario})")
  User findByClaveUsuario(@Param("claveUsuario") String claveUsuario);

  @Select("SELECT COUNT(*) FROM usuarios WHERE LOWER(usuario) = LOWER(#{usuario})")
  int countByUsername(@Param("usuario") String usuario);

  @Select("SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(#{correo})")
  int countByCorreo(@Param("correo") String correo);

  @Select("SELECT COUNT(*) FROM usuarios WHERE LOWER(correo) = LOWER(#{correo}) AND id_usuario <> #{idUsuario}")
  int countByCorreoExcludingId(@Param("correo") String correo, @Param("idUsuario") Integer idUsuario);

  @Select("SELECT COUNT(*) FROM usuarios WHERE UPPER(clave_usuario) = UPPER(#{claveUsuario})")
  int countByClaveUsuario(@Param("claveUsuario") String claveUsuario);

  @Select("SELECT COUNT(*) FROM roles WHERE id_rol = #{id}")
  int countRol(@Param("id") Integer id);

  @Select("SELECT COUNT(*) FROM tipos_usuario WHERE id_tipo_usuario = #{id}")
  int countTipoUsuario(@Param("id") Integer id);

  @Select("SELECT COUNT(*) FROM programas_educativos WHERE id_programa_educativo = #{id}")
  int countProgramaEducativo(@Param("id") Integer id);

  @Insert("""
      INSERT INTO usuarios (
        id_rol, id_tipo_usuario, id_programa_educativo, nombre, apellido_paterno,
        apellido_materno, usuario, password_hash, correo, telefono, clave_usuario, activo
      ) VALUES (
        #{idRol}, #{idTipoUsuario}, #{idProgramaEducativo}, #{nombre}, #{apellidoPaterno},
        #{apellidoMaterno}, #{usuario}, #{passwordHash}, #{correo}, #{telefono}, #{claveUsuario}, TRUE
      )
      """)
  @Options(useGeneratedKeys = true, keyProperty = "idUsuario", keyColumn = "id_usuario")
  int insert(User user);

  @Update("""
      UPDATE usuarios
      SET id_rol = #{idRol},
          id_tipo_usuario = #{idTipoUsuario},
          id_programa_educativo = #{idProgramaEducativo},
          nombre = #{nombre},
          apellido_paterno = #{apellidoPaterno},
          apellido_materno = #{apellidoMaterno},
          correo = #{correo},
          telefono = #{telefono},
          actualizado_en = NOW()
      WHERE id_usuario = #{idUsuario}
      """)
  int update(User user);

  @Update("UPDATE usuarios SET activo = #{activo}, actualizado_en = NOW() WHERE id_usuario = #{idUsuario}")
  int updateStatus(@Param("idUsuario") Integer idUsuario, @Param("activo") Boolean activo);

  @Update("UPDATE usuarios SET password_hash = #{passwordHash}, actualizado_en = NOW() WHERE usuario = #{usuario}")
  int updatePasswordHashByUsername(@Param("usuario") String usuario, @Param("passwordHash") String passwordHash);
}
