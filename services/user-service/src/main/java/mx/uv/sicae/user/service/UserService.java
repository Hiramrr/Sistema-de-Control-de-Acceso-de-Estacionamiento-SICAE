package mx.uv.sicae.user.service;

import jakarta.annotation.PostConstruct;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import mx.uv.sicae.user.dto.RegisterUserRequest;
import mx.uv.sicae.user.dto.UpdateUserRequest;
import mx.uv.sicae.user.exception.ApiException;
import mx.uv.sicae.user.mapper.UserMapper;
import mx.uv.sicae.user.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
  private static final int ADMIN_ROLE = 1;
  private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final String adminSeedPassword;

  public UserService(
      UserMapper userMapper,
      PasswordEncoder passwordEncoder,
      @Value("${sicae.admin-seed-password}") String adminSeedPassword) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
    this.adminSeedPassword = adminSeedPassword;
  }

  @PostConstruct
  public void normalizeSeedPassword() {
    User admin = userMapper.findByUsername("admin");
    if (admin != null && admin.getPasswordHash() != null && admin.getPasswordHash().startsWith("TEMP:")) {
      userMapper.updatePasswordHashByUsername("admin", passwordEncoder.encode(adminSeedPassword));
    }
  }

  public User authenticate(String usuario, String contrasena) {
    requireText(usuario, "usuario", 50);
    requireText(contrasena, "contrasena", 120);
    User user = userMapper.findByUsername(usuario);
    if (user == null || !Boolean.TRUE.equals(user.getActivo())
        || !passwordEncoder.matches(contrasena, user.getPasswordHash())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Credenciales invalidas o usuario inactivo");
    }
    return user;
  }

  public User register(RegisterUserRequest request, Integer requesterRole) {
    requireAdmin(requesterRole);
    validateRegister(request);
    if (userMapper.countByUsername(request.usuario()) > 0) {
      throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con el mismo username");
    }
    if (userMapper.countByCorreo(request.correo()) > 0) {
      throw new ApiException(HttpStatus.CONFLICT, "Ya existe un usuario con el mismo correo");
    }

    User user = new User();
    user.setIdRol(request.idRol());
    user.setIdTipoUsuario(request.idTipoUsuario());
    user.setIdProgramaEducativo(request.idProgramaEducativo());
    user.setNombre(request.nombre().trim());
    user.setApellidoPaterno(request.apellidoPaterno().trim());
    user.setApellidoMaterno(trimOrNull(request.apellidoMaterno()));
    user.setUsuario(request.usuario().trim());
    user.setPasswordHash(passwordEncoder.encode(request.contrasena()));
    user.setCorreo(request.correo().trim().toLowerCase(Locale.ROOT));
    user.setTelefono(request.telefono().trim());
    user.setClaveUsuario(generateClave(request));
    user.setActivo(true);
    userMapper.insert(user);
    return findById(user.getIdUsuario());
  }

  public User update(Integer idUsuario, UpdateUserRequest request) {
    if (idUsuario == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "idUsuario es obligatorio");
    }
    User existing = findById(idUsuario);
    validateUpdate(request);
    if (userMapper.countByCorreoExcludingId(request.correo(), idUsuario) > 0) {
      throw new ApiException(HttpStatus.CONFLICT, "Ya existe otro usuario con el mismo correo");
    }

    existing.setIdRol(request.idRol());
    existing.setIdTipoUsuario(request.idTipoUsuario());
    existing.setIdProgramaEducativo(request.idProgramaEducativo());
    existing.setNombre(request.nombre().trim());
    existing.setApellidoPaterno(request.apellidoPaterno().trim());
    existing.setApellidoMaterno(trimOrNull(request.apellidoMaterno()));
    existing.setCorreo(request.correo().trim().toLowerCase(Locale.ROOT));
    existing.setTelefono(request.telefono().trim());
    userMapper.update(existing);
    return findById(idUsuario);
  }

  public User findById(Integer idUsuario) {
    if (idUsuario == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "idUsuario es obligatorio");
    }
    User user = userMapper.findById(idUsuario);
    if (user == null) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
    }
    return user;
  }

  public User findByClaveUsuario(String claveUsuario) {
    requireText(claveUsuario, "claveUsuario", 20);
    User user = userMapper.findByClaveUsuario(claveUsuario);
    if (user == null) {
      throw new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado");
    }
    return user;
  }

  public User changeStatus(Integer idUsuario, Boolean activo, Integer requesterRole) {
    requireAdmin(requesterRole);
    if (idUsuario == null || activo == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "idUsuario y activo son obligatorios");
    }
    findById(idUsuario);
    userMapper.updateStatus(idUsuario, activo);
    return findById(idUsuario);
  }

  private void validateRegister(RegisterUserRequest request) {
    if (request == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de usuario obligatorios");
    }
    validateCatalogs(request.idRol(), request.idTipoUsuario(), request.idProgramaEducativo());
    requireText(request.nombre(), "nombre", 80);
    requireText(request.apellidoPaterno(), "apellidoPaterno", 80);
    maxText(request.apellidoMaterno(), "apellidoMaterno", 80);
    requireText(request.usuario(), "usuario", 50);
    requireText(request.contrasena(), "contrasena", 72);
    validateEmail(request.correo());
    requireText(request.telefono(), "telefono", 20);
  }

  private void validateUpdate(UpdateUserRequest request) {
    if (request == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Datos de usuario obligatorios");
    }
    validateCatalogs(request.idRol(), request.idTipoUsuario(), request.idProgramaEducativo());
    requireText(request.nombre(), "nombre", 80);
    requireText(request.apellidoPaterno(), "apellidoPaterno", 80);
    maxText(request.apellidoMaterno(), "apellidoMaterno", 80);
    validateEmail(request.correo());
    requireText(request.telefono(), "telefono", 20);
  }

  private void validateCatalogs(Integer idRol, Integer idTipoUsuario, Integer idProgramaEducativo) {
    if (idRol == null || idTipoUsuario == null || idProgramaEducativo == null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "rol, tipo de usuario y programa educativo son obligatorios");
    }
    if (userMapper.countRol(idRol) == 0) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Rol inexistente");
    }
    if (userMapper.countTipoUsuario(idTipoUsuario) == 0) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Tipo de usuario inexistente");
    }
    if (userMapper.countProgramaEducativo(idProgramaEducativo) == 0) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Programa educativo inexistente");
    }
  }

  private void validateEmail(String correo) {
    requireText(correo, "correo", 120);
    if (!EMAIL.matcher(correo).matches()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Formato de correo invalido");
    }
  }

  private void requireAdmin(Integer role) {
    if (role == null || role != ADMIN_ROLE) {
      throw new ApiException(HttpStatus.FORBIDDEN, "Operacion permitida solo para administradores");
    }
  }

  private void requireText(String value, String field, int max) {
    if (value == null || value.isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, field + " es obligatorio");
    }
    maxText(value, field, max);
  }

  private void maxText(String value, String field, int max) {
    if (value != null && value.length() > max) {
      throw new ApiException(HttpStatus.BAD_REQUEST, field + " excede el tamano maximo");
    }
  }

  private String trimOrNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private String generateClave(RegisterUserRequest request) {
    String prefix = (first(request.nombre()) + first(request.apellidoPaterno()) + "R")
        .toUpperCase(Locale.ROOT)
        .replaceAll("[^A-Z]", "U");
    for (int i = 0; i < 100; i++) {
      String key = prefix + "-" + ThreadLocalRandom.current().nextInt(100, 1000);
      if (userMapper.countByClaveUsuario(key) == 0) {
        return key;
      }
    }
    throw new ApiException(HttpStatus.CONFLICT, "No fue posible generar una clave de usuario unica");
  }

  private String first(String value) {
    return value == null || value.isBlank() ? "U" : value.substring(0, 1);
  }
}
