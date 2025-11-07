package com.example.jobboard.controller;

import com.example.jobboard.model.JobPosting;
import com.example.jobboard.model.JobType;
import com.example.jobboard.repository.CompanyRepository;
import com.example.jobboard.repository.JobPostingRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/jobs")
public class JobPostingController {

    @Autowired
    private JobPostingRepository jobPostingRepository;

    @Autowired
    private CompanyRepository companyRepository; // Cần để lấy danh sách công ty

    // Hàm chung để load dữ liệu cho form (Công ty và Loại công việc)
    private void loadFormData(Model model) {
        model.addAttribute("companies", companyRepository.findAll());
        model.addAttribute("jobTypes", JobType.values()); // Lấy tất cả giá trị Enum
    }

    // 1. Hiển thị danh sách
    @GetMapping
    public String listJobs(Model model) {
        model.addAttribute("jobPostings", jobPostingRepository.findAll());
        return "job/list"; // Trả về job/list.html
    }

    // 2. Hiển thị form Thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("jobPosting", new JobPosting());
        model.addAttribute("pageTitle", "Đăng tin tuyển dụng mới");
        loadFormData(model); // Load danh sách công ty và loại công việc
        return "job/form"; // Trả về job/form.html
    }

    // 3. Xử lý lưu (Thêm mới hoặc Cập nhật)
    @PostMapping("/save")
    public String saveJob(@Valid @ModelAttribute("jobPosting") JobPosting jobPosting,
                          BindingResult bindingResult,
                          Model model,
                          RedirectAttributes redirectAttributes) {

        // Nếu có lỗi validation
        if (bindingResult.hasErrors()) {
            String pageTitle = jobPosting.getId() == null ? "Đăng tin tuyển dụng mới" : "Chỉnh sửa tin tuyển dụng";
            model.addAttribute("pageTitle", pageTitle);
            loadFormData(model); // Rất quan trọng: Phải load lại data cho form khi có lỗi
            return "job/form";
        }

        jobPostingRepository.save(jobPosting);

        String message = jobPosting.getId() == null ? "Đăng tin thành công!" : "Cập nhật tin thành công!";
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/jobs"; // Chuyển hướng về trang danh sách
    }

    // 4. Hiển thị form Cập nhật
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<JobPosting> jobPosting = jobPostingRepository.findById(id);
        if (jobPosting.isPresent()) {
            model.addAttribute("jobPosting", jobPosting.get());
            model.addAttribute("pageTitle", "Chỉnh sửa tin tuyển dụng");
            loadFormData(model); // Load danh sách công ty và loại công việc
            return "job/form";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy tin tuyển dụng!");
            return "redirect:/jobs";
        }
    }

    // 5. Xử lý Xóa
    @GetMapping("/delete/{id}")
    public String deleteJob(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            jobPostingRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa tin tuyển dụng thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xóa tin tuyển dụng.");
        }
        return "redirect:/jobs";
    }
}