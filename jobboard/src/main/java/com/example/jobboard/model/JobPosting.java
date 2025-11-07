package com.example.jobboard.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "job_postings")
@Getter
@Setter
public class JobPosting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotEmpty(message = "Tiêu đề không được để trống")
    @Size(min = 5, message = "Tiêu đề phải có ít nhất 5 ký tự")
    @Column(nullable = false)
    private String title;

    @NotEmpty(message = "Mô tả không được để trống")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @NotEmpty(message = "Địa điểm không được để trống")
    @Column(nullable = false)
    private String location;

    private String salary;

    @NotNull(message = "Loại công việc không được để trống")
    @Enumerated(EnumType.STRING) // Lưu tên Enum (FULL_TIME, ...) vào DB
    @Column(nullable = false)
    private JobType jobType;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate postedDate;

    // Quan hệ Many-to-One
    // 'company_id' là tên cột khóa ngoại trong bảng 'job_postings'
    @NotNull(message = "Vui lòng chọn một công ty") // Đảm bảo Job nào cũng phải có công ty
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // Tự động gán ngày hiện tại khi tạo mới
    @PrePersist
    public void prePersist() {
        if (postedDate == null) {
            postedDate = LocalDate.now();
        }
    }
}