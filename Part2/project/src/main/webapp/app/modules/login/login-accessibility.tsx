import React from 'react';

const LoginAccessibilityPage = () => {
  return (
    <div className="container mt-4">
      <h1>Declaração de Acessibilidade – Página de Autenticação (Login)</h1>

      <h2>1. Compromisso de Acessibilidade</h2>
      <p>
        A página de Login da aplicação Project Management compromete-se a garantir que todos os utilizadores, independentemente das suas
        capacidades, possam aceder e utilizar o conteúdo e funcionalidades da aplicação de forma eficaz. Esta declaração está em
        conformidade com o Decreto-Lei n.º 83/2018, de 19 de outubro de 2018, que transpõe a Diretiva (UE) 2016/2102 do Parlamento Europeu e
        do Conselho relativa à acessibilidade dos sítios web e das aplicações móveis.
      </p>

      <h2>2. Estado de Conformidade</h2>
      <p>
        Esta página está <strong>parcialmente conforme</strong> com as Diretrizes de Acessibilidade para Conteúdo Web (WCAG) 2.2, nível AA,
        devido às melhorias contínuas implementadas em novembro/dezembro de 2025. A violação de nível A identificada (campo sem rótulo) foi
        corrigida; persistem algumas questões de nível AA (ex.: contraste em dispositivos móveis) em análise.
      </p>

      <h2>3. Padrões de Acessibilidade</h2>
      <p>Esta página segue as Diretrizes de Acessibilidade para Conteúdo Web (WCAG) 2.2, nível AA, incluindo:</p>
      <ul>
        <li>
          <strong>Critério de Sucesso 1.3.1 Informação e Relações (Nível A):</strong> A informação, estrutura e relações transmitidas
          através da apresentação podem ser determinadas de forma programática. O uso de <strong>role=&quot;form&quot;</strong> e{' '}
          <strong>aria-labelledby</strong> permite que leitores de ecrã determinem o propósito e a estrutura do formulário de autenticação.
        </li>
        <li>
          <strong>Critério de Sucesso 1.3.5 Identificar o Propósito de Entrada (Nível AA):</strong> Os campos de utilizador e palavra-passe
          possuem atributos apropriados para identificação automática.
        </li>
        <li>
          <strong>Critério de Sucesso 2.4.6 Cabeçalhos e Etiquetas (Nível AA):</strong> Cabeçalhos e etiquetas descrevem o tópico ou
          finalidade. O <strong>aria-labelledby</strong> liga o formulário ao título, tornando o propósito claro.
        </li>
        <li>
          <strong>Critério de Sucesso 3.3.2 Etiquetas ou Instruções (Nível A):</strong> Etiquetas ou instruções são fornecidas quando o
          conteúdo requer entrada do utilizador. Todos os campos possuem etiquetas visíveis e programaticamente associadas.
        </li>
        <li>
          <strong>Critério de Sucesso 4.1.2 Nome, Função, Valor (Nível A):</strong> Para todos os componentes de interface, o nome e a
          função podem ser determinados de forma programática. O <strong>role=&quot;form&quot;</strong> e <strong>aria-labelledby</strong>{' '}
          garantem que o nome e função do formulário são acessíveis.
        </li>
        <li>
          <strong>Critério de Sucesso 4.1.3 Mensagens de Estado (Nível AA):</strong> Mensagens de estado podem ser determinadas de forma
          programática através de funções ou propriedades. Mensagens de erro utilizam <strong>role=&quot;alert&quot;</strong> para anúncio
          imediato.
        </li>
      </ul>

      <h2>4. Recursos de Acessibilidade Implementados</h2>

      <h3>4.1. Formulário de Autenticação</h3>
      <ul>
        <li>
          <strong>role=&quot;form&quot;:</strong> O formulário de login está identificado com o papel ARIA &quot;form&quot;, permitindo que
          utilizadores de leitores de ecrã reconheçam e naveguem diretamente para o formulário.
        </li>
        <li>
          <strong>aria-labelledby=&quot;login-title&quot;:</strong> O formulário está associado programaticamente ao título do modal,
          garantindo que o leitor de ecrã anuncia o propósito do formulário ao entrar na região.
        </li>
        <li>
          <strong>id=&quot;login-title&quot;:</strong> O título do formulário tem um identificador único, referenciado por aria-labelledby.
        </li>
      </ul>

      <h3>4.2. Campos de Entrada</h3>
      <ul>
        <li>
          <strong>Campo Nome de Utilizador:</strong> Possui etiqueta visível e programaticamente associada, placeholder descritivo e
          validação de campo obrigatório.
        </li>
        <li>
          <strong>Campo Palavra-passe:</strong> Possui etiqueta visível e programaticamente associada, placeholder descritivo e validação de
          campo obrigatório.
        </li>
        <li>
          <strong>Checkbox &quot;Lembrar sessão&quot;:</strong> Corrigido para incluir <strong>id=&quot;rememberMe&quot;</strong>,{' '}
          <strong>&lt;Label for=&quot;rememberMe&quot;&gt;</strong> explicitamente associado, e <strong>aria-label</strong> como fallback.
          Esta correção eliminou a violação WCAG &quot;Ensure every form element has a label&quot;.
        </li>
      </ul>

      <h3>4.3. Mensagens de Erro e Feedback</h3>
      <ul>
        <li>
          <strong>role=&quot;alert&quot;:</strong> Mensagens de erro de autenticação utilizam o papel ARIA &quot;alert&quot;, garantindo que
          são anunciadas imediatamente pelos leitores de ecrã assim que surgem.
        </li>
        <li>
          <strong>Feedback Visual:</strong> Erros são apresentados com cor distinta (vermelho) e texto explicativo claro.
        </li>
      </ul>

      <h3>4.4. Navegação por Teclado</h3>
      <ul>
        <li>
          <strong>Navegação Completa:</strong> Todos os elementos interativos (campos, checkbox, botões, links) são acessíveis através da
          tecla Tab.
        </li>
        <li>
          <strong>Ordem de Tabulação Lógica:</strong> A ordem de foco segue a estrutura visual: nome de utilizador → palavra-passe → lembrar
          sessão → cancelar → submeter.
        </li>
        <li>
          <strong>Indicadores de Foco Visíveis:</strong> Elementos focados apresentam indicadores visuais claros para utilizadores de
          teclado.
        </li>
        <li>
          <strong>autoFocus:</strong> O campo de nome de utilizador recebe foco automático ao abrir o modal, facilitando o início imediato
          da interação.
        </li>
      </ul>

      <h3>4.5. Links de Apoio</h3>
      <ul>
        <li>
          <strong>Recuperação de Palavra-passe:</strong> Link claramente identificado para recuperação de palavra-passe, acessível por
          teclado.
        </li>
        <li>
          <strong>Registo de Conta:</strong> Link para criação de nova conta, acessível por teclado e com texto descritivo.
        </li>
      </ul>

      <h2>5. Melhorias Implementadas (Novembro/Dezembro 2025)</h2>
      <p>As seguintes melhorias foram efetivamente implementadas para aumentar a acessibilidade da página de Login:</p>
      <ul>
        <li>
          <strong>Correção do Checkbox &quot;Lembrar sessão&quot;:</strong> Adicionado <strong>id=&quot;rememberMe&quot;</strong> ao input e{' '}
          <strong>&lt;Label for=&quot;rememberMe&quot;&gt;</strong> explicitamente associado. Esta correção eliminou a violação WCAG de
          nível A &quot;Ensure every form element has a label&quot; identificada pelo Axe DevTools.
        </li>
        <li>
          <strong>Formulário com ARIA:</strong> Adicionado <strong>role=&quot;form&quot;</strong> e{' '}
          <strong>aria-labelledby=&quot;login-title&quot;</strong> ao elemento Form, permitindo que leitores de ecrã identifiquem e anunciem
          o propósito do formulário.
        </li>
        <li>
          <strong>aria-label no Checkbox:</strong> Adicionado <strong>aria-label</strong> como fallback no checkbox para garantir
          compatibilidade com diferentes tecnologias assistivas.
        </li>
        <li>
          <strong>role=&quot;alert&quot; em Mensagens de Erro:</strong> O alerta de falha de autenticação utiliza{' '}
          <strong>role=&quot;alert&quot;</strong> para anúncio imediato pelos leitores de ecrã.
        </li>
        <li>
          <strong>Registo com react-hook-form:</strong> Todos os campos, incluindo o checkbox &quot;rememberMe&quot;, são registados com{' '}
          <strong>&#123;...register(&apos;rememberMe&apos;)&#125;</strong> para manter a lógica de submissão.
        </li>
      </ul>

      <h2>6. Conteúdo Não Acessível</h2>
      <p>As seguintes limitações conhecidas existem atualmente:</p>
      <ul>
        <li>
          <strong>Contraste em Dispositivos Móveis:</strong> Algumas questões de contraste de nível AA foram identificadas pelo Lighthouse
          em visualização mobile. Estão em análise para correção futura.
        </li>
        <li>
          <strong>Modal de Login:</strong> O modal de login pode apresentar desafios de navegação para alguns leitores de ecrã mais antigos.
          Recomenda-se a utilização de navegadores e tecnologias assistivas atualizados.
        </li>
      </ul>

      <h2>7. Metodologia de Avaliação</h2>
      <p>A conformidade desta página foi avaliada através de:</p>
      <ul>
        <li>
          <strong>Ferramentas Automatizadas:</strong> Axe DevTools, WAVE Web Accessibility Evaluation Tool, Lighthouse Accessibility Audit.
        </li>
        <li>
          <strong>Testes Manuais:</strong> Navegação por teclado, testes com leitores de ecrã (NVDA, VoiceOver).
        </li>
        <li>
          <strong>Revisão de Código:</strong> Análise do código TSX/HTML e atributos ARIA para garantir conformidade com especificações W3C.
        </li>
        <li>
          <strong>Comparação Antes/Depois:</strong> Relatórios Lighthouse comparando scores de acessibilidade antes e depois das correções
          (Desktop: 0.89 → 0.93; Mobile: 0.85 → 0.89).
        </li>
      </ul>

      <h2>8. Tecnologias de Apoio Compatíveis</h2>
      <p>Esta página foi testada e é compatível com:</p>
      <ul>
        <li>
          <strong>Leitores de Ecrã:</strong> JAWS 2021+, NVDA 2020+, VoiceOver (macOS 10.15+, iOS 13+), TalkBack (Android 9+), Narrator
          (Windows 10+)
        </li>
        <li>
          <strong>Navegadores:</strong> Chrome/Chromium, Firefox, Safari, Microsoft Edge (versões atualizadas)
        </li>
        <li>
          <strong>Navegação por Teclado:</strong> Totalmente suportada em todos os navegadores modernos
        </li>
      </ul>

      <h2>9. Data da Declaração e Revisão</h2>
      <p>
        <strong>Data da declaração:</strong> 4 de dezembro de 2025
      </p>
      <p>
        <strong>Data da última revisão:</strong> 4 de dezembro de 2025
      </p>
      <p>
        <strong>Próxima revisão prevista:</strong> Junho de 2026
      </p>

      <h2>10. Contacto e Feedback</h2>
      <p>Para relatar problemas de acessibilidade, solicitar informações adicionais ou fornecer feedback:</p>
      <ul>
        <li>
          <strong>Email:</strong> <a href="mailto:acessibilidade@project-management.com">acessibilidade@project-management.com</a>
        </li>
        <li>
          <strong>Telefone:</strong> +351 923 456 789
        </li>
        <li>
          <strong>Tempo de resposta:</strong> Comprometemo-nos a responder a todas as consultas de acessibilidade no prazo de 5 dias úteis.
        </li>
      </ul>

      <h2>11. Procedimento de Reclamação</h2>
      <p>
        Em caso de resposta insatisfatória ou ausência de resposta às solicitações de acessibilidade, pode apresentar uma reclamação à
        Agência para a Modernização Administrativa (AMA), conforme estabelecido no Decreto-Lei n.º 83/2018:
      </p>
      <ul>
        <li>
          <strong>Website:</strong> <a href="https://www.acessibilidade.gov.pt">www.acessibilidade.gov.pt</a>
        </li>
        <li>
          <strong>Email:</strong> <a href="mailto:info.acessibilidade@ama.gov.pt">info.acessibilidade@ama.gov.pt</a>
        </li>
      </ul>

      <h2>12. Monitorização e Melhoria Contínua</h2>
      <p>
        Comprometemo-nos a realizar avaliações regulares de acessibilidade e a implementar melhorias contínuas. Esta página será reavaliada
        semestralmente com ferramentas automatizadas e testes com utilizadores reais para assegurar a conformidade contínua com as
        diretrizes de acessibilidade.
      </p>

      <h2>13. Documentação Técnica</h2>
      <p>Para documentação técnica detalhada sobre as implementações de acessibilidade, incluindo:</p>
      <ul>
        <li>Especificações W3C WAI-ARIA utilizadas</li>
        <li>Critérios de sucesso WCAG 2.2 atendidos</li>
        <li>Detalhes de implementação de atributos ARIA</li>
        <li>Procedimentos de teste e relatórios</li>
      </ul>
      <p>
        Consulte a documentação técnica de acessibilidade disponível no repositório do projeto ou contacte a equipa de desenvolvimento
        através dos canais mencionados acima.
      </p>

      <h2>14. Referências Normativas</h2>
      <ul>
        <li>Decreto-Lei n.º 83/2018, de 19 de outubro - Acessibilidade dos sítios web e das aplicações móveis de organismos públicos</li>
        <li>Diretiva (UE) 2016/2102 do Parlamento Europeu e do Conselho</li>
        <li>Web Content Accessibility Guidelines (WCAG) 2.2 - W3C Recommendation</li>
        <li>WAI-ARIA 1.2 - W3C Recommendation</li>
        <li>ARIA Authoring Practices Guide (APG) - W3C Working Group Note</li>
      </ul>

      <div className="alert alert-info mt-4">
        <strong>Nota:</strong> Esta declaração de acessibilidade é revista e atualizada regularmente para refletir as melhorias contínuas
        implementadas na aplicação.
      </div>
    </div>
  );
};

export default LoginAccessibilityPage;
