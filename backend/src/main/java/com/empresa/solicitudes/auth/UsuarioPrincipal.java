package com.empresa.solicitudes.auth;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.empresa.solicitudes.usuario.Usuario;

public class UsuarioPrincipal implements UserDetails {

	private static final String ROL = "ROLE_USUARIO";

	private final Long id;

	private final String nombre;

	private final String email;

	private final String passwordHash;

	public UsuarioPrincipal(Long id, String nombre, String email, String passwordHash) {
		this.id = id;
		this.nombre = nombre;
		this.email = email;
		this.passwordHash = passwordHash;
	}

	public static UsuarioPrincipal desde(Usuario usuario) {
		return new UsuarioPrincipal(
				usuario.getId(),
				usuario.getNombre(),
				usuario.getEmail(),
				usuario.getPasswordHash());
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public String getEmail() {
		return email;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority(ROL));
	}

	@Override
	public String getPassword() {
		return passwordHash;
	}

	@Override
	public String getUsername() {
		return email;
	}

}