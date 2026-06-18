package io.donghun.quizy.user.domain;

import io.donghun.quizy.common.BaseEntity;
import io.donghun.quizy.user.constants.Major;
import io.donghun.quizy.user.constants.Role;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@Table(name = "users")
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Major major;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(nullable = false)
    private Long totalScore;

    @Builder
    public User(
            String email,
            String password,
            Role role,
            Major major,
            String name
    ){
        this.email=email;
        this.password=password;
        this.role=role;
        this.major=major;
        this.name=name;
        this.totalScore = 0L;
    }

    public void addScore(long points) {
        this.totalScore += points;
    }
}
