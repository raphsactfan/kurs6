package app.services;

import app.dao.UserRepository;
import app.entities.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder encoder;

    // Метод для аутентификации
    public boolean authenticate(String login, String password) {
        Optional<User> user = userRepository.findByLogin(login);  // Находим пользователя по логину
        if (user.isEmpty()) {
            System.out.println("Пользователь не найден: " + login);
            return false;  // Если пользователь не найден
        }

        String raw = password;  // Введённый пароль
        String hashed = user.get().getPassword();  // Пароль из базы данных

        // Сравниваем введённый пароль с паролем из базы
        System.out.println("Введённый пароль: " + raw);
        System.out.println("Пароль из БД:    " + hashed);
        System.out.println("Совпадение: " + encoder.matches(raw, hashed));

        return encoder.matches(raw, hashed);  // Возвращаем результат сравнения паролей
    }

    // Метод для получения пользователя по логину
    public User getUserByLogin(String login) {
        return userRepository.findByLogin(login)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + login));  // Возвращаем пользователя по логину
    }
}


