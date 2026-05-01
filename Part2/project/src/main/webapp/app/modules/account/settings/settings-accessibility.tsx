import React from 'react';

const SettingsAccessibilityPage = () => {
  return (
    <div className="container mt-4">
      <h1>Declaração de Acessibilidade – Página de Definições de Utilizador (Settings)</h1>

      <h2>1. Compromisso de Acessibilidade</h2>
      <p>
        A página de Definições (Settings) da aplicação Project Management compromete-se a garantir que todos os utilizadores,
        independentemente das suas capacidades, possam aceder e utilizar o conteúdo e funcionalidades da aplicação de forma eficaz. Esta
        declaração está em conformidade com o Decreto-Lei n.º 83/2018, de 19 de outubro de 2018, que transpõe a Diretiva (UE) 2016/2102 do
        Parlamento Europeu e do Conselho relativa à acessibilidade dos sítios web e das aplicações móveis.
      </p>

      <h2>2. Estado de Conformidade</h2>
      <p>
        Esta página está <strong>parcialmente conforme</strong> com as Diretrizes de Acessibilidade para Conteúdo Web (WCAG) 2.2, nível AA,
        devido às melhorias contínuas implementadas em novembro/dezembro de 2025.
      </p>

      <h2>3. Padrões de Acessibilidade</h2>
      <p>Esta página segue as Diretrizes de Acessibilidade para Conteúdo Web (WCAG) 2.2, nível AA, incluindo:</p>
      <ul>
        <li>
          <strong>Critério de Sucesso 1.3.1 Informação e Relações (Nível A):</strong> A informação, estrutura e relações transmitidas
          através da apresentação podem ser determinadas de forma programática. Os campos de formulário possuem etiquetas programaticamente
          associadas.
        </li>
        <li>
          <strong>Critério de Sucesso 1.3.5 Identificar o Propósito de Entrada (Nível AA):</strong> Os campos de nome, apelido e email
          possuem atributos apropriados para identificação automática do tipo de dados.
        </li>
        <li>
          <strong>Critério de Sucesso 2.4.6 Cabeçalhos e Etiquetas (Nível AA):</strong> Cabeçalhos e etiquetas descrevem o tópico ou
          finalidade. O título da página identifica claramente que se trata das definições de utilizador.
        </li>
        <li>
          <strong>Critério de Sucesso 3.3.1 Identificação de Erros (Nível A):</strong> Se um erro de entrada for detetado automaticamente, o
          item que apresenta erro é identificado e o erro é descrito ao utilizador em texto.
        </li>
        <li>
          <strong>Critério de Sucesso 3.3.2 Etiquetas ou Instruções (Nível A):</strong> Etiquetas ou instruções são fornecidas quando o
          conteúdo requer entrada do utilizador. Todos os campos possuem etiquetas visíveis.
        </li>
        <li>
          <strong>Critério de Sucesso 4.1.2 Nome, Função, Valor (Nível A):</strong> Para todos os componentes de interface, o nome e a
          função podem ser determinados de forma programática.
        </li>
        <li>
          <strong>Critério de Sucesso 4.1.3 Mensagens de Estado (Nível AA):</strong> Mensagens de estado (sucesso/erro) podem ser
          determinadas de forma programática através de funções ou propriedades.
        </li>
      </ul>

      <h2>4. Recursos de Acessibilidade Implementados</h2>

      <h3>4.1. Formulário de Definições</h3>
      <ul>
        <li>
          <strong>id=&quot;settings-form&quot;:</strong> O formulário de definições possui um identificador único para referência
          programática.
        </li>
        <li>
          <strong>id=&quot;settings-title&quot;:</strong> O título da página tem um identificador único, permitindo associação programática.
        </li>
        <li>
          <strong>ValidatedForm:</strong> Utilização do componente ValidatedForm do JHipster que garante validação acessível com mensagens
          de erro descritivas.
        </li>
      </ul>

      <h3>4.2. Campos de Entrada</h3>
      <ul>
        <li>
          <strong>Campo Primeiro Nome (firstName):</strong> Possui etiqueta visível, placeholder descritivo, validação de campo obrigatório
          com limites de caracteres (1-50), e <strong>id=&quot;firstName&quot;</strong> programaticamente associado.
        </li>
        <li>
          <strong>Campo Último Nome (lastName):</strong> Possui etiqueta visível, placeholder descritivo, validação de campo obrigatório com
          limites de caracteres (1-50), e <strong>id=&quot;lastName&quot;</strong> programaticamente associado.
        </li>
        <li>
          <strong>Campo Email:</strong> Possui etiqueta visível, placeholder descritivo, validação de formato de email, limites de
          caracteres (5-254), e tipo apropriado <strong>type=&quot;email&quot;</strong>.
        </li>
        <li>
          <strong>Campo Idioma (langKey):</strong> Lista de seleção com opções claramente etiquetadas para cada idioma disponível, com{' '}
          <strong>id=&quot;langKey&quot;</strong> programaticamente associado.
        </li>
      </ul>

      <h3>4.3. Validação e Mensagens de Feedback</h3>
      <ul>
        <li>
          <strong>Validação em Tempo Real:</strong> O componente ValidatedField fornece feedback imediato sobre erros de validação.
        </li>
        <li>
          <strong>Mensagens de Erro Descritivas:</strong> Cada campo possui mensagens de erro específicas (ex.: &quot;O primeiro nome é
          obrigatório&quot;, &quot;O email deve ter entre 5 e 254 caracteres&quot;).
        </li>
        <li>
          <strong>Toast de Sucesso:</strong> Após submissão bem-sucedida, uma mensagem toast é apresentada confirmando a gravação das
          definições.
        </li>
      </ul>

      <h3>4.4. Navegação por Teclado</h3>
      <ul>
        <li>
          <strong>Navegação Completa:</strong> Todos os elementos interativos (campos, lista de seleção, botão) são acessíveis através da
          tecla Tab.
        </li>
        <li>
          <strong>Ordem de Tabulação Lógica:</strong> A ordem de foco segue a estrutura visual: primeiro nome → último nome → email → idioma
          → guardar.
        </li>
        <li>
          <strong>Indicadores de Foco Visíveis:</strong> Elementos focados apresentam indicadores visuais claros para utilizadores de
          teclado.
        </li>
      </ul>

      <h3>4.5. Internacionalização</h3>
      <ul>
        <li>
          <strong>Suporte Multilingue:</strong> A página suporta múltiplos idiomas através do sistema de tradução do JHipster
          (react-jhipster).
        </li>
        <li>
          <strong>Seleção de Idioma Acessível:</strong> O utilizador pode alterar o idioma da interface através de uma lista de seleção
          acessível.
        </li>
      </ul>

      <h2>5. Melhorias Implementadas (Novembro/Dezembro 2025)</h2>
      <p>As seguintes melhorias foram verificadas e/ou implementadas para garantir a acessibilidade da página de Definições:</p>
      <ul>
        <li>
          <strong>Campos com ValidatedField:</strong> Todos os campos utilizam o componente ValidatedField que garante etiquetas
          programaticamente associadas e mensagens de erro acessíveis.
        </li>
        <li>
          <strong>IDs Únicos:</strong> Todos os campos possuem identificadores únicos (<strong>id=&quot;firstName&quot;</strong>,{' '}
          <strong>id=&quot;lastName&quot;</strong>, <strong>id=&quot;langKey&quot;</strong>) garantindo referência programática correta.
        </li>
        <li>
          <strong>Validação Integrada:</strong> Mensagens de validação são apresentadas de forma acessível, com texto descritivo para cada
          tipo de erro.
        </li>
        <li>
          <strong>Feedback de Sucesso:</strong> Utilização de toast notifications para confirmar ações bem-sucedidas.
        </li>
      </ul>

      <h2>6. Conteúdo Não Acessível</h2>
      <p>As seguintes limitações conhecidas existem atualmente:</p>
      <ul>
        <li>
          <strong>Contraste em Dispositivos Móveis:</strong> Algumas questões de contraste podem existir em visualização mobile. Estão em
          análise para correção futura.
        </li>
        <li>
          <strong>Mensagens Toast:</strong> As mensagens toast podem não ser anunciadas por todos os leitores de ecrã em todas as
          configurações.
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
          <strong>Revisão de Código:</strong> Análise do código TSX/HTML e atributos para garantir conformidade com especificações W3C.
        </li>
        <li>
          <strong>Validação de Formulários:</strong> Verificação de que todos os campos possuem etiquetas associadas e mensagens de erro
          descritivas.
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

export default SettingsAccessibilityPage;
