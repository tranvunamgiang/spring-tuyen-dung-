package com.example.jobboard.controller;

import com.example.jobboard.model.Company;
import com.example.jobboard.repository.CompanyRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/companies")
public class CompanyController {

    @Autowired
    private CompanyRepository companyRepository;

    // 1. Hiển thị danh sách
    @GetMapping
    public String listCompanies(Model model) {
        model.addAttribute("companies", companyRepository.findAll());
        return "company/list"; // Trả về company/list.html
    }

    // 2. Hiển thị form Thêm mới
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("company", new Company());
        model.addAttribute("pageTitle", "Thêm Công ty mới");
        return "company/form"; // Trả về company/form.html
    }

    // 3. Xử lý lưu (Thêm mới hoặc Cập nhật)
    @PostMapping("/save")
    public String saveCompany(@Valid @ModelAttribute("company") Company company,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        // Nếu có lỗi validation
        if (bindingResult.hasErrors()) {
            // Đặt lại pageTitle dựa trên việc là form thêm mới hay chỉnh sửa
            String pageTitle = company.getId() == null ? "Thêm Công ty mới" : "Chỉnh sửa Công ty";
            model.addAttribute("pageTitle", pageTitle);
            return "company/form"; // Trả lại trang form với các lỗi
        }

        // Lưu vào DB
        companyRepository.save(company);

        // Thêm flash message để thông báo thành công
        String message = company.getId() == null ? "Thêm công ty thành công!" : "Cập nhật công ty thành công!";
        redirectAttributes.addFlashAttribute("successMessage", message);

        return "redirect:/companies"; // Chuyển hướng về trang danh sách
    }

    // 4. Hiển thị form Cập nhật
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Company> company = companyRepository.findById(id);
        if (company.isPresent()) {
            model.addAttribute("company", company.get());
            model.addAttribute("pageTitle", "Chỉnh sửa Công ty"); // Đặt tiêu đề
            return "company/form";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy công ty!");
            return "redirect:/companies";
        }
    }

    // 5. Xử lý Xóa
    @GetMapping("/delete/{id}")
    public String deleteCompany(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            companyRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xóa công ty thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Xóa thất bại! Có thể công ty đang có tin tuyển dụng.");
        }
        return "redirect:/companies";
    }
}