package com.example.jobboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.URL;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "companies")
@Getter
@Setter
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(message = "Tên công ty không được để trống")
    @Size(max = 100, message = "Tên công ty không được vượt quá 100 ký tự")
    @Column(nullable = false, length = 100)
    private String name;

    @NotEmpty(message = "Địa chỉ không được để trống")
    @Column(nullable = false)
    private String address;

    @URL(message = "Website phải là một URL hợp lệ")
    private String website;

    @NotEmpty(message = "Email không được để trống")
    @Email(message = "Email phải là một địa chỉ email hợp lệ")
    @Column(nullable = false, unique = true)
    private String email;

    // Quan hệ One-to-Many
    // 'mappedBy = "company"' chỉ ra rằng phía 'JobPosting' sẽ quản lý mối quan hệ
    // CascadeType.ALL: Khi xóa 1 company, tất cả JobPosting liên quan cũng bị xóa
    // orphanRemoval = true: Khi xóa 1 JobPosting khỏi danh sách của Company, nó cũng bị xóa khỏi DB
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<JobPosting> jobPostings = new HashSet<>();

    // Constructors, equals, hashCode (Lombok @Getter @Setter đã xử lý)
}