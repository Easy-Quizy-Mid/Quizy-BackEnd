package io.donghun.quizy.user.domain;

import io.donghun.quizy.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "refresh_token")
@NoArgsConstructor
public class RefreshToken extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 512, unique = true)
    private String refreshToken;

    @Column(nullable = false)
    private LocalDateTime expiredAt;


    @Builder
    public RefreshToken(
            String refreshToken,
            LocalDateTime expiredAt,
            User user
    ){
        this.refreshToken=refreshToken;
        this.expiredAt=expiredAt;
        this.user=user;
        this.deletedAt=null;
    }

    public void logout(){
        this.deletedAt=LocalDateTime.now();
    }

}
