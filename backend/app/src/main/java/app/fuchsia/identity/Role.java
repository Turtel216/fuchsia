package app.fuchsia.identity;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public enum Role {
    OWNER,
    ADMIN,
    MEMBER;

    public GrantedAuthority authrority() {
        return new SimpleGrantedAuthority("ROLE_" + name());
    }
}
