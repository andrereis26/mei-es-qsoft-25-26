# BackstopJS Report - GabrielProenca

Relatório dos testes visuais gerados pelo BackstopJS (Puppeteer engine).

## Conteúdo desta pasta
- `bitmaps_reference/` — Imagens de referência (baseline) geradas com `backstop reference`.
- `bitmaps_test/<timestamp>/` — Imagens de teste geradas com `backstop test` (inclui `report.json` e `failed_diff_*.png` quando aplicável).
- `html_report/` — Relatório HTML (abrir index.html ou servir a pasta localmente).
- `engine_scripts/` — Scripts de engine utilizados (Puppeteer/Playwright) para login e navegação.
- `backstop.json` — Configuração do BackstopJS utilizada para os testes.

## Resumo do resultado (última execução)
- 10 Passed, 2 Failed
- Timestamp do teste: `20251202-210732`  
(veja `bitmaps_test/20251202-210732/report.json` para detalhes completos)

## Como visualizar o relatório
1. No terminal, dentro desta pasta, execute:

```powershell
npx serve html_report -l 3002
# depois abra http://localhost:3002 no browser
``` 

ou simplesmente abra `html_report/index.html` no seu explorador.

## Como reproduzir os testes localmente
1. Certifique-se de que existe um build estático:
```powershell
cd "Part2\project"
Test-Path "target\classes\static\index.html"
```
2. Sirva a build com fallback (SPA):
```powershell
npx serve -s target/classes/static -l 8081
```
3. Gere as referências e execute os testes:
```powershell
npx backstop reference --config backstop.json
npx backstop test --config backstop.json
```

## Notas
- As duas falhas (phone view) têm diferenças de 3.59% e 1.56% (threshold 0.5%). Muitas vezes isso é causado por variações de renderização (tipicamente em viewports móveis) — ajuste de `misMatchThreshold` pode ser aplicado se justificado.
- Se preferir, pode aprovar as imagens novas como baseline:
```powershell
npx backstop approve --config backstop.json
```

---
Gerado automaticamente pela análise; inclua no relatório individual se necessário.