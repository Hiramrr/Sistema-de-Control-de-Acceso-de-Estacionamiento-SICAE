package mx.uv.sicae.user.model;

import java.time.OffsetDateTime;

public class User {
  private Integer idUsuario;
  private Integer idRol;
  private Integer idTipoUsuario;
  private Integer idProgramaEducativo;
  private String rol;
  private String tipoUsuario;
  private String programaEducativo;
  private String nombre;
  private String apellidoPaterno;
  private String apellidoMaterno;
  private String usuario;
  private String passwordHash;
  private String correo;
  private String telefono;
  private String claveUsuario;
  private Boolean activo;
  private OffsetDateTime creadoEn;
  private OffsetDateTime actualizadoEn;

  public String nombreCompleto() {
    String materno = apellidoMaterno == null || apellidoMaterno.isBlank() ? "" : " " + apellidoMaterno;
    return nombre + " " + apellidoPaterno + materno;
  }

  public Integer getIdUsuario() { return idUsuario; }
  public void setIdUsuario(Integer idUsuario) { this.idUsuario = idUsuario; }
  public Integer getIdRol() { return idRol; }
  public void setIdRol(Integer idRol) { this.idRol = idRol; }
  public Integer getIdTipoUsuario() { return idTipoUsuario; }
  public void setIdTipoUsuario(Integer idTipoUsuario) { this.idTipoUsuario = idTipoUsuario; }
  public Integer getIdProgramaEducativo() { return idProgramaEducativo; }
  public void setIdProgramaEducativo(Integer idProgramaEducativo) { this.idProgramaEducativo = idProgramaEducativo; }
  public String getRol() { return rol; }
  public void setRol(String rol) { this.rol = rol; }
  public String getTipoUsuario() { return tipoUsuario; }
  public void setTipoUsuario(String tipoUsuario) { this.tipoUsuario = tipoUsuario; }
  public String getProgramaEducativo() { return programaEducativo; }
  public void setProgramaEducativo(String programaEducativo) { this.programaEducativo = programaEducativo; }
  public String getNombre() { return nombre; }
  public void setNombre(String nombre) { this.nombre = nombre; }
  public String getApellidoPaterno() { return apellidoPaterno; }
  public void setApellidoPaterno(String apellidoPaterno) { this.apellidoPaterno = apellidoPaterno; }
  public String getApellidoMaterno() { return apellidoMaterno; }
  public void setApellidoMaterno(String apellidoMaterno) { this.apellidoMaterno = apellidoMaterno; }
  public String getUsuario() { return usuario; }
  public void setUsuario(String usuario) { this.usuario = usuario; }
  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
  public String getCorreo() { return correo; }
  public void setCorreo(String correo) { this.correo = correo; }
  public String getTelefono() { return telefono; }
  public void setTelefono(String telefono) { this.telefono = telefono; }
  public String getClaveUsuario() { return claveUsuario; }
  public void setClaveUsuario(String claveUsuario) { this.claveUsuario = claveUsuario; }
  public Boolean getActivo() { return activo; }
  public void setActivo(Boolean activo) { this.activo = activo; }
  public OffsetDateTime getCreadoEn() { return creadoEn; }
  public void setCreadoEn(OffsetDateTime creadoEn) { this.creadoEn = creadoEn; }
  public OffsetDateTime getActualizadoEn() { return actualizadoEn; }
  public void setActualizadoEn(OffsetDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
