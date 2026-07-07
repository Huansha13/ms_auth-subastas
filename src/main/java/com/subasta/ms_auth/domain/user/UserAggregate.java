package com.subasta.ms_auth.domain.user;

import java.util.List;

public class UserAggregate {
    private User user;
    private Long idEmpresa;

    public UserAggregate(User user, Long idEmpresa) {
        this.user = user;
        this.idEmpresa = idEmpresa;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }
}
