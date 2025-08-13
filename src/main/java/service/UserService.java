package service;

import model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import repo.UserRepository;

@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo){ this.repo = repo; }

    @Transactional(readOnly = true)    // routes to READ
    public User get(Long id){ return repo.findById(id).orElse(null); }

    @Transactional                      // routes to WRITE
    public User create(String name, String email){ return repo.save(new User(null, name, email)); }
}
