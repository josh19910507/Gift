package com.giftplatform.config;

import com.giftplatform.entity.User;
import com.giftplatform.entity.WishlistItem;
import com.giftplatform.repository.UserRepository;
import com.giftplatform.repository.WishlistItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** 示範資料：資料庫為空時建立兩個示範帳號（密碼皆為 demo1234） */
@Configuration
public class SeedData {
    @Bean
    CommandLineRunner seed(UserRepository users, WishlistItemRepository items) {
        return args -> {
            if (users.count() > 0) return;
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            User mei = users.save(new User("mei@example.com", "小梅", encoder.encode("demo1234")));
            User kai = users.save(new User("kai@example.com", "阿凱", encoder.encode("demo1234")));
            items.save(new WishlistItem(mei, "手沖咖啡濾杯組", "最近迷上手沖，想要一組陶瓷濾杯", "NT$800-1,200", null, "生日"));
            items.save(new WishlistItem(mei, "植栽：龜背芋", "想幫書桌加一點綠意", "NT$500 以內", null, "入厝"));
            items.save(new WishlistItem(kai, "機械鍵盤鍵帽組", "喜歡低調的灰藍色系", "NT$1,000-1,500", null, "聖誕節"));
        };
    }
}
