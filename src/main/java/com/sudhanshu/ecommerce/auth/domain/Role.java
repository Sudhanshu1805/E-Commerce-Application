package com.sudhanshu.ecommerce.auth.domain;
import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true, nullable = false, length = 50)
    private String name;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if(!(o instanceof Role other)) return false;
        return name != null && name.equals(other.name);
    }

    @Override
    public int hashCode(){
        return name == null ? 0 : name.hashCode();
    }

    @Override
    public String toString(){
        return "Role {id=%d, name = '%s'}".formatted(id, name);
    }
}
