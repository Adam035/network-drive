package io.github.adam035.networkdrive.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "recovery_keys")
public class RecoveryKeyEntity extends BaseEntity {

    @OneToOne
    @JoinColumn(name = "user_id")
    private UserEntity user;

    @Column(name = "public_key")
    private byte[] publicKey;

    @Column(name = "encrypted_private_key")
    private byte[] encryptedPrivateKey;

    private byte[] nonce;

}
