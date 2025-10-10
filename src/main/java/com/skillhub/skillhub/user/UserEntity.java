package com.skillhub.skillhub.user;

import com.skillhub.skillhub.booking.BookingEntity;
import com.skillhub.skillhub.common.BaseEntity;
import com.skillhub.skillhub.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;


@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@EntityListeners(AuditingEntityListener.class)
public class UserEntity extends BaseEntity {
    private static final String GENERATOR_NAME = "users_gen";
    private static final String SEQUENCE_NAME = "users_seq";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = GENERATOR_NAME)
    @SequenceGenerator(name = GENERATOR_NAME, sequenceName = SEQUENCE_NAME, allocationSize = 1)
    private Long id;

    @NotBlank
    @Size(max = 20)
    @Column(name = "first_name", nullable = false, length = 20)
    private String firstName;

    @NotBlank
    @Size(max = 20)
    @Column(name = "last_name", nullable = false, length = 20)
    private String lastName;

//    @Size(max = 20)
//    @Column(name = "username", nullable = false, length = 20)
//    private String username;

    @Email
    @NotBlank
    @Column(name = "email", unique = true)
    private String email;

    @NotBlank
    @Size(min = 4, max = 100)
    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BookingEntity> bookings = new ArrayList<>();


}

