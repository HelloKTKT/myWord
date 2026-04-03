package com.myword.config;

import com.myword.entity.Category;
import com.myword.entity.User;
import com.myword.repository.CategoryRepository;
import com.myword.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 检查是否已经有分类数据
        if (categoryRepository.count() == 0) {
            // 添加默认分类数据
            // 根分类：技术文档
            Category techDoc = new Category();
            techDoc.setName("技术文档");
            techDoc.setParent(null);
            techDoc = categoryRepository.save(techDoc);

            // 子分类：前端开发
            Category frontend = new Category();
            frontend.setName("前端开发");
            frontend.setParent(techDoc);
            categoryRepository.save(frontend);

            // 子分类：后端开发
            Category backend = new Category();
            backend.setName("后端开发");
            backend.setParent(techDoc);
            categoryRepository.save(backend);

            // 子分类：移动开发
            Category mobile = new Category();
            mobile.setName("移动开发");
            mobile.setParent(techDoc);
            categoryRepository.save(mobile);

            // 根分类：产品管理
            Category product = new Category();
            product.setName("产品管理");
            product.setParent(null);
            product = categoryRepository.save(product);

            // 子分类：需求分析
            Category requirement = new Category();
            requirement.setName("需求分析");
            requirement.setParent(product);
            categoryRepository.save(requirement);

            // 子分类：用户体验
            Category ux = new Category();
            ux.setName("用户体验");
            ux.setParent(product);
            categoryRepository.save(ux);

            // 根分类：公司制度
            Category company = new Category();
            company.setName("公司制度");
            company.setParent(null);
            categoryRepository.save(company);

            System.out.println("默认分类数据初始化完成！");
        }
        
        // 检查 admin3 用户是否存在
        User adminUser = userRepository.findByUsername("admin3");
        if (adminUser == null) {
            // 创建管理员用户
            adminUser = new User();
            adminUser.setUsername("admin3");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setAdmin(true);
            userRepository.save(adminUser);
            System.out.println("管理员用户 admin3 创建完成！");
        }
        
        // 检查 user 用户是否存在
        User normalUser = userRepository.findByUsername("user");
        if (normalUser == null) {
            // 创建普通用户
            normalUser = new User();
            normalUser.setUsername("user");
            normalUser.setPassword(passwordEncoder.encode("user123"));
            normalUser.setAdmin(false);
            userRepository.save(normalUser);
            System.out.println("普通用户 user 创建完成！");
        }
    }
}
