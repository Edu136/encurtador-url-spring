package encurtador.url.controller;

import encurtador.url.entity.Url;
import encurtador.url.exception.ResourceNotFoundException;
import encurtador.url.service.UrlService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.net.URI;
import java.util.Optional;

@RestController
@RequestMapping("/api/urls")
@Validated
@RequiredArgsConstructor
public class UrlController {

    private final UrlService service;

    @Operation(summary = "Cria uma URL encurtada")
    @PostMapping
    public ResponseEntity<Url> create(
            @Parameter(description = "URL original a ser encurtada", required = true)
            @RequestParam @NotBlank String originalUrl,
            @Parameter(description = "Tamanho opcional do código gerado")
            @RequestParam(required = false) @Positive Integer codeLength
    ) {
        Url created = service.create(originalUrl, codeLength != null ? codeLength : 0);
        return ResponseEntity.created(URI.create("/" + created.getShortCode())).body(created);
    }

    @Operation(summary = "Redireciona a partir do código encurtado")
    @GetMapping("/{code}")
    public RedirectView redirect(@Parameter(description = "Código curto gerado") @PathVariable("code") String code) {
        Optional<Url> urlOpt = service.findByShortCode(code);
        if (urlOpt.isEmpty()) {
            throw new ResourceNotFoundException("Código não encontrado: " + code);
        }
        Url url = urlOpt.get();
        service.registerAccess(url);
        RedirectView redirect = new RedirectView();
        redirect.setUrl(url.getOriginalUrl());
        return redirect;
    }
}
