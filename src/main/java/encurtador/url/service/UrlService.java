package encurtador.url.service;

import encurtador.url.entity.Url;
import encurtador.url.repository.UrlRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UrlService {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int DEFAULT_CODE_LENGTH = 8;
    private final SecureRandom random = new SecureRandom();

    private final UrlRepository repository;

    @Transactional
    public Url create(@Valid String originalUrl, int codeLength) {
        String shortCode = generateUniqueCode(codeLength > 0 ? codeLength : DEFAULT_CODE_LENGTH);
        Url url = Url.builder()
                .originalUrl(originalUrl)
                .shortCode(shortCode)
                .accessCount(0)
                .build();
        return repository.save(url);
    }

    public Optional<Url> findByShortCode(String shortCode) {
        return repository.findByShortCode(shortCode);
    }

    @Transactional
    public void registerAccess(Url url) {
        url.setAccessCount(url.getAccessCount() + 1);
        repository.save(url);
    }

    private String generateUniqueCode(int length) {
        String code;
        do {
            code = randomCode(length);
        } while (repository.existsByShortCode(code));
        return code;
    }

    private String randomCode(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
