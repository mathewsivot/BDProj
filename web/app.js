(function () {
  const e = React.createElement;
  const useEffect = React.useEffect;
  const useMemo = React.useMemo;
  const useState = React.useState;

  const api = {
    async request(path, options) {
      const response = await fetch(path, {
        headers: { "Content-Type": "application/json" },
        ...options
      });
      const text = await response.text();
      const data = text ? JSON.parse(text) : null;
      if (!response.ok) {
        throw new Error(data && data.error ? data.error : "Request failed");
      }
      return data;
    },
    get(path) {
      return this.request(path);
    },
    post(path, body) {
      return this.request(path, { method: "POST", body: JSON.stringify(body) });
    },
    put(path, body) {
      return this.request(path, { method: "PUT", body: JSON.stringify(body) });
    },
    del(path) {
      return this.request(path, { method: "DELETE" });
    }
  };

  const resources = [
    {
      key: "pessoas",
      title: "Pessoas",
      subtitle: "Base cadastral completa com endereco e telefones.",
      path: "/api/pessoas",
      image: "/assets/home",
      listLabel: "Cadastros mestre",
      getId: (item) => item.idPessoa,
      deletePath: (item) => "/api/pessoas/" + item.idPessoa,
      updatePath: (item) => "/api/pessoas/" + item.idPessoa,
      columns: [
        { label: "ID", render: (item) => item.idPessoa },
        { label: "Nome", render: (item) => item.primeiroNome + " " + item.sobrenome },
        { label: "CPF", render: (item) => item.cpf },
        { label: "Cidade", render: (item) => item.cidade },
        { label: "Telefones", render: (item) => (item.telefones || []).join(", ") }
      ],
      fields: [
        { key: "primeiroNome", label: "Primeiro nome" },
        { key: "sobrenome", label: "Sobrenome" },
        { key: "cpf", label: "CPF" },
        { key: "dataNascimento", label: "Data nascimento", type: "date" },
        { key: "email", label: "Email" },
        { key: "rua", label: "Rua" },
        { key: "numero", label: "Numero" },
        { key: "bairro", label: "Bairro" },
        { key: "cidade", label: "Cidade" },
        { key: "estado", label: "Estado" },
        { key: "cep", label: "CEP" },
        { key: "telefones", label: "Telefones separados por virgula", type: "textarea", full: true }
      ],
      empty: {
        primeiroNome: "", sobrenome: "", cpf: "", dataNascimento: "", email: "", rua: "", numero: "",
        bairro: "", cidade: "", estado: "", cep: "", telefones: ""
      },
      toForm: (item) => ({
        primeiroNome: item.primeiroNome || "",
        sobrenome: item.sobrenome || "",
        cpf: item.cpf || "",
        dataNascimento: item.dataNascimento || "",
        email: item.email || "",
        rua: item.rua || "",
        numero: item.numero || "",
        bairro: item.bairro || "",
        cidade: item.cidade || "",
        estado: item.estado || "",
        cep: item.cep || "",
        telefones: (item.telefones || []).join(", ")
      }),
      toPayload: (form) => ({
        primeiroNome: form.primeiroNome,
        sobrenome: form.sobrenome,
        cpf: form.cpf,
        dataNascimento: form.dataNascimento,
        email: form.email,
        rua: form.rua,
        numero: form.numero,
        bairro: form.bairro,
        cidade: form.cidade,
        estado: form.estado,
        cep: form.cep,
        telefones: form.telefones.split(",").map((item) => item.trim()).filter(Boolean)
      })
    },
    {
      key: "locais",
      title: "Locais",
      subtitle: "Espacos, tipos e capacidade total.",
      path: "/api/locais",
      image: "/assets/events",
      listLabel: "Venues",
      getId: (item) => item.idLocal,
      deletePath: (item) => "/api/locais/" + item.idLocal,
      updatePath: (item) => "/api/locais/" + item.idLocal,
      columns: [
        { label: "ID", render: (item) => item.idLocal },
        { label: "Nome", render: (item) => item.nomeLocal },
        { label: "Capacidade", render: (item) => item.capacidadeTotal },
        { label: "Tipo", render: (item) => item.tipo },
        { label: "Cidade", render: (item) => item.cidade }
      ],
      fields: [
        { key: "nomeLocal", label: "Nome local" },
        { key: "capacidadeTotal", label: "Capacidade", type: "number" },
        { key: "tipo", label: "Tipo" },
        { key: "rua", label: "Rua" },
        { key: "numero", label: "Numero" },
        { key: "bairro", label: "Bairro" },
        { key: "cidade", label: "Cidade" },
        { key: "estado", label: "Estado" },
        { key: "cep", label: "CEP" }
      ],
      empty: { nomeLocal: "", capacidadeTotal: "", tipo: "", rua: "", numero: "", bairro: "", cidade: "", estado: "", cep: "" },
      toForm: (item) => ({ ...item }),
      toPayload: (form) => ({ ...form, capacidadeTotal: Number(form.capacidadeTotal) })
    },
    {
      key: "categorias",
      title: "Categorias",
      subtitle: "Classificacao principal dos eventos.",
      path: "/api/categorias",
      image: "/assets/event",
      listLabel: "Taxonomia",
      getId: (item) => item.idCategoria,
      deletePath: (item) => "/api/categorias/" + item.idCategoria,
      updatePath: (item) => "/api/categorias/" + item.idCategoria,
      columns: [
        { label: "ID", render: (item) => item.idCategoria },
        { label: "Categoria", render: (item) => item.nomeCategoria },
        { label: "Descricao", render: (item) => item.descricao }
      ],
      fields: [
        { key: "nomeCategoria", label: "Nome categoria" },
        { key: "descricao", label: "Descricao", type: "textarea", full: true }
      ],
      empty: { nomeCategoria: "", descricao: "" },
      toForm: (item) => ({ ...item }),
      toPayload: (form) => ({ ...form })
    },
    {
      key: "eventos",
      title: "Eventos",
      subtitle: "Cruza local e categoria para abrir uma programacao.",
      path: "/api/eventos",
      image: "/assets/event",
      listLabel: "Agenda base",
      getId: (item) => item.idEvento,
      deletePath: (item) => "/api/eventos/" + item.idEvento,
      updatePath: (item) => "/api/eventos/" + item.idEvento,
      columns: [
        { label: "ID", render: (item) => item.idEvento },
        { label: "Local", render: (item) => item.nomeLocal },
        { label: "Categoria", render: (item) => item.nomeCategoria }
      ],
      fields: [
        { key: "idLocal", label: "Local", type: "select", optionsFrom: "locais", optionValue: "idLocal", optionLabel: (item) => item.nomeLocal + " - " + item.cidade },
        { key: "idCategoria", label: "Categoria", type: "select", optionsFrom: "categorias", optionValue: "idCategoria", optionLabel: (item) => item.nomeCategoria }
      ],
      empty: { idLocal: "", idCategoria: "" },
      toForm: (item) => ({ idLocal: String(item.idLocal || ""), idCategoria: String(item.idCategoria || "") }),
      toPayload: (form) => ({ idLocal: Number(form.idLocal), idCategoria: Number(form.idCategoria) })
    },
    {
      key: "organizadores",
      title: "Organizadores",
      subtitle: "Subtipo de pessoa com identificador de organizacao.",
      path: "/api/organizadores",
      image: "/assets/events",
      listLabel: "Stakeholders",
      getId: (item) => item.idPessoa,
      deletePath: (item) => "/api/organizadores/" + item.idPessoa,
      updatePath: (item) => "/api/organizadores/" + item.idPessoa,
      columns: [
        { label: "Pessoa", render: (item) => item.nomePessoa },
        { label: "ID Organizador", render: (item) => item.idOrganizador },
        { label: "Empresa", render: (item) => item.nomeEmpresa },
        { label: "Avaliacao", render: (item) => item.avaliacaoMedia }
      ],
      fields: [
        { key: "idPessoa", label: "Pessoa", type: "select", optionsFrom: "pessoas", optionValue: "idPessoa", optionLabel: (item) => item.primeiroNome + " " + item.sobrenome },
        { key: "idOrganizador", label: "ID organizador", type: "number" },
        { key: "nomeEmpresa", label: "Nome empresa" },
        { key: "avaliacaoMedia", label: "Avaliacao media", type: "decimal" }
      ],
      empty: { idPessoa: "", idOrganizador: "", nomeEmpresa: "", avaliacaoMedia: "" },
      toForm: (item) => ({
        idPessoa: String(item.idPessoa || ""),
        idOrganizador: String(item.idOrganizador || ""),
        nomeEmpresa: item.nomeEmpresa || "",
        avaliacaoMedia: item.avaliacaoMedia == null ? "" : String(item.avaliacaoMedia)
      }),
      toPayload: (form) => ({
        idPessoa: Number(form.idPessoa),
        idOrganizador: Number(form.idOrganizador),
        nomeEmpresa: form.nomeEmpresa,
        avaliacaoMedia: form.avaliacaoMedia === "" ? null : Number(form.avaliacaoMedia)
      })
    },
    {
      key: "participantes",
      title: "Participantes",
      subtitle: "Subtipo de pessoa para inscricoes e presenca.",
      path: "/api/participantes",
      image: "/assets/events",
      listLabel: "Audience",
      getId: (item) => item.idPessoa,
      deletePath: (item) => "/api/participantes/" + item.idPessoa,
      updatePath: (item) => "/api/participantes/" + item.idPessoa,
      columns: [
        { label: "Pessoa", render: (item) => item.nomePessoa },
        { label: "ID Participante", render: (item) => item.idParticipante },
        { label: "Cadastro", render: (item) => item.dataCadastro }
      ],
      fields: [
        { key: "idPessoa", label: "Pessoa", type: "select", optionsFrom: "pessoas", optionValue: "idPessoa", optionLabel: (item) => item.primeiroNome + " " + item.sobrenome },
        { key: "idParticipante", label: "ID participante", type: "number" },
        { key: "dataCadastro", label: "Data cadastro", type: "date" }
      ],
      empty: { idPessoa: "", idParticipante: "", dataCadastro: "" },
      toForm: (item) => ({
        idPessoa: String(item.idPessoa || ""),
        idParticipante: String(item.idParticipante || ""),
        dataCadastro: item.dataCadastro || ""
      }),
      toPayload: (form) => ({
        idPessoa: Number(form.idPessoa),
        idParticipante: Number(form.idParticipante),
        dataCadastro: form.dataCadastro
      })
    },
    {
      key: "inscricoes",
      title: "Inscricoes",
      subtitle: "Controla status de pagamento e valor pago por evento.",
      path: "/api/inscricoes",
      image: "/assets/events",
      listLabel: "Transactions",
      getId: (item) => item.idInscricao,
      deletePath: (item) => "/api/inscricoes/" + item.idInscricao,
      updatePath: (item) => "/api/inscricoes/" + item.idInscricao,
      columns: [
        { label: "ID", render: (item) => item.idInscricao },
        { label: "Participante", render: (item) => item.nomeParticipante },
        { label: "Evento", render: (item) => item.nomeEvento },
        { label: "Status", render: (item) => item.statusPagamento },
        { label: "Valor", render: (item) => item.valorPago }
      ],
      fields: [
        { key: "idPessoaParticipante", label: "Participante", type: "select", optionsFrom: "participantes", optionValue: "idPessoa", optionLabel: (item) => item.nomePessoa },
        { key: "idEvento", label: "Evento", type: "select", optionsFrom: "eventos", optionValue: "idEvento", optionLabel: (item) => "Evento #" + item.idEvento + " - " + item.nomeCategoria },
        { key: "dataInscricao", label: "Data inscricao", type: "date" },
        { key: "statusPagamento", label: "Status pagamento" },
        { key: "valorPago", label: "Valor pago", type: "decimal" },
        { key: "formaPagamento", label: "Forma pagamento" }
      ],
      empty: { idPessoaParticipante: "", idEvento: "", dataInscricao: "", statusPagamento: "", valorPago: "", formaPagamento: "" },
      toForm: (item) => ({
        idPessoaParticipante: String(item.idPessoaParticipante || ""),
        idEvento: String(item.idEvento || ""),
        dataInscricao: item.dataInscricao || "",
        statusPagamento: item.statusPagamento || "",
        valorPago: item.valorPago == null ? "" : String(item.valorPago),
        formaPagamento: item.formaPagamento || ""
      }),
      toPayload: (form) => ({
        idPessoaParticipante: Number(form.idPessoaParticipante),
        idEvento: Number(form.idEvento),
        dataInscricao: form.dataInscricao,
        statusPagamento: form.statusPagamento,
        valorPago: Number(form.valorPago),
        formaPagamento: form.formaPagamento
      })
    },
    {
      key: "atividades",
      title: "Atividades",
      subtitle: "Cronograma interno de cada evento.",
      path: "/api/atividades",
      image: "/assets/event",
      listLabel: "Schedule",
      getId: (item) => item.idEvento + ":" + item.numAtividade,
      deletePath: (item) => "/api/atividades/" + item.idEvento + "/" + item.numAtividade,
      updatePath: (item) => "/api/atividades/" + item.idEvento + "/" + item.numAtividade,
      columns: [
        { label: "Evento", render: (item) => item.nomeEvento },
        { label: "Numero", render: (item) => item.numAtividade },
        { label: "Titulo", render: (item) => item.titulo },
        { label: "Inicio", render: (item) => item.horarioInicio },
        { label: "Fim", render: (item) => item.horarioFim }
      ],
      fields: [
        { key: "idEvento", label: "Evento", type: "select", optionsFrom: "eventos", optionValue: "idEvento", optionLabel: (item) => "Evento #" + item.idEvento + " - " + item.nomeCategoria },
        { key: "numAtividade", label: "Numero atividade", type: "number" },
        { key: "titulo", label: "Titulo" },
        { key: "descricao", label: "Descricao", type: "textarea", full: true },
        { key: "horarioInicio", label: "Horario inicio", type: "time" },
        { key: "horarioFim", label: "Horario fim", type: "time" },
        { key: "tipo", label: "Tipo" }
      ],
      empty: { idEvento: "", numAtividade: "", titulo: "", descricao: "", horarioInicio: "", horarioFim: "", tipo: "" },
      toForm: (item) => ({
        idEvento: String(item.idEvento || ""),
        numAtividade: String(item.numAtividade || ""),
        titulo: item.titulo || "",
        descricao: item.descricao || "",
        horarioInicio: item.horarioInicio || "",
        horarioFim: item.horarioFim || "",
        tipo: item.tipo || ""
      }),
      toPayload: (form) => ({
        idEvento: Number(form.idEvento),
        numAtividade: Number(form.numAtividade),
        titulo: form.titulo,
        descricao: form.descricao,
        horarioInicio: form.horarioInicio,
        horarioFim: form.horarioFim,
        tipo: form.tipo
      })
    },
    {
      key: "organiza",
      title: "Organiza",
      subtitle: "Relaciona organizadores e eventos.",
      path: "/api/organiza",
      image: "/assets/events",
      listLabel: "N:N Organizador x Evento",
      getId: (item) => item.idPessoaOrganizador + ":" + item.idEvento,
      deletePath: (item) => "/api/organiza/" + item.idPessoaOrganizador + "/" + item.idEvento,
      updatePath: (item) => "/api/organiza/" + item.idPessoaOrganizador + "/" + item.idEvento,
      columns: [
        { label: "Organizador", render: (item) => item.nomeOrganizador },
        { label: "Evento", render: (item) => item.nomeEvento }
      ],
      fields: [
        { key: "idPessoaOrganizador", label: "Organizador", type: "select", optionsFrom: "organizadores", optionValue: "idPessoa", optionLabel: (item) => item.nomePessoa + " / " + item.nomeEmpresa },
        { key: "idEvento", label: "Evento", type: "select", optionsFrom: "eventos", optionValue: "idEvento", optionLabel: (item) => "Evento #" + item.idEvento + " - " + item.nomeCategoria }
      ],
      empty: { idPessoaOrganizador: "", idEvento: "" },
      toForm: (item) => ({
        idPessoaOrganizador: String(item.idPessoaOrganizador || ""),
        idEvento: String(item.idEvento || "")
      }),
      toPayload: (form) => ({
        idPessoaOrganizador: Number(form.idPessoaOrganizador),
        idEvento: Number(form.idEvento)
      })
    },
    {
      key: "prestigia",
      title: "Prestigia",
      subtitle: "Liga inscricoes a atividades especificas.",
      path: "/api/prestigia",
      image: "/assets/event",
      listLabel: "Presenca em atividades",
      getId: (item) => item.idInscricao + ":" + item.idEvento + ":" + item.numAtividade,
      deletePath: (item) => "/api/prestigia/" + item.idInscricao + "/" + item.idEvento + "/" + item.numAtividade,
      updatePath: (item) => "/api/prestigia/" + item.idInscricao + "/" + item.idEvento + "/" + item.numAtividade,
      columns: [
        { label: "Inscricao", render: (item) => item.idInscricao },
        { label: "Evento", render: (item) => item.nomeEvento },
        { label: "Atividade", render: (item) => item.tituloAtividade }
      ],
      fields: [
        { key: "idInscricao", label: "Inscricao", type: "select", optionsFrom: "inscricoes", optionValue: "idInscricao", optionLabel: (item) => "Inscricao #" + item.idInscricao + " - " + item.nomeParticipante },
        { key: "atividadeRef", label: "Atividade", type: "select", optionsFrom: "atividades", optionValue: "ref", optionLabel: (item) => "Evento #" + item.idEvento + " / Atv " + item.numAtividade + " - " + item.titulo }
      ],
      empty: { idInscricao: "", atividadeRef: "" },
      toForm: (item) => ({
        idInscricao: String(item.idInscricao || ""),
        atividadeRef: item.idEvento + ":" + item.numAtividade
      }),
      toPayload: (form) => {
        const parts = String(form.atividadeRef || "").split(":");
        return {
          idInscricao: Number(form.idInscricao),
          idEvento: Number(parts[0]),
          numAtividade: Number(parts[1])
        };
      }
    },
    {
      key: "requer",
      title: "Requer",
      subtitle: "Dependencias entre atividades.",
      path: "/api/requer",
      image: "/assets/event",
      listLabel: "Prerequisitos",
      getId: (item) => item.idEventoOrigem + ":" + item.numAtividadeOrigem + ":" + item.idEventoRequisito + ":" + item.numAtividadeRequisito,
      deletePath: (item) => "/api/requer/" + item.idEventoOrigem + "/" + item.numAtividadeOrigem + "/" + item.idEventoRequisito + "/" + item.numAtividadeRequisito,
      updatePath: (item) => "/api/requer/" + item.idEventoOrigem + "/" + item.numAtividadeOrigem + "/" + item.idEventoRequisito + "/" + item.numAtividadeRequisito,
      columns: [
        { label: "Origem", render: (item) => item.origemLabel },
        { label: "Requisito", render: (item) => item.requisitoLabel }
      ],
      fields: [
        { key: "origemRef", label: "Atividade origem", type: "select", optionsFrom: "atividades", optionValue: "ref", optionLabel: (item) => "Evento #" + item.idEvento + " / Atv " + item.numAtividade + " - " + item.titulo },
        { key: "requisitoRef", label: "Atividade requisito", type: "select", optionsFrom: "atividades", optionValue: "ref", optionLabel: (item) => "Evento #" + item.idEvento + " / Atv " + item.numAtividade + " - " + item.titulo }
      ],
      empty: { origemRef: "", requisitoRef: "" },
      toForm: (item) => ({
        origemRef: item.idEventoOrigem + ":" + item.numAtividadeOrigem,
        requisitoRef: item.idEventoRequisito + ":" + item.numAtividadeRequisito
      }),
      toPayload: (form) => {
        const origem = String(form.origemRef || "").split(":");
        const requisito = String(form.requisitoRef || "").split(":");
        return {
          idEventoOrigem: Number(origem[0]),
          numAtividadeOrigem: Number(origem[1]),
          idEventoRequisito: Number(requisito[0]),
          numAtividadeRequisito: Number(requisito[1])
        };
      }
    }
  ];

  function App() {
    const [active, setActive] = useState(resources[0].key);
    const [records, setRecords] = useState({});
    const [selectedRows, setSelectedRows] = useState({});
    const [forms, setForms] = useState(() => {
      const initial = {};
      resources.forEach((resource) => {
        initial[resource.key] = { ...resource.empty };
      });
      return initial;
    });
    const [status, setStatus] = useState({ kind: "idle", text: "" });

    const activeResource = useMemo(
      () => resources.find((resource) => resource.key === active),
      [active]
    );

    const dependencies = useMemo(() => {
      const copy = { ...records };
      copy.atividades = (records.atividades || []).map((item) => ({ ...item, ref: item.idEvento + ":" + item.numAtividade }));
      return copy;
    }, [records]);

    useEffect(() => {
      loadAll();
    }, []);

    async function loadAll() {
      try {
        const entries = await Promise.all(resources.map(async (resource) => [resource.key, await api.get(resource.path)]));
        const next = {};
        entries.forEach(([key, value]) => {
          next[key] = value;
        });
        setRecords(next);
      } catch (error) {
        setStatus({ kind: "error", text: error.message });
      }
    }

    function updateForm(resourceKey, field, value) {
      setForms((current) => ({
        ...current,
        [resourceKey]: { ...current[resourceKey], [field]: value }
      }));
    }

    function selectRecord(resource, item) {
      setSelectedRows((current) => ({ ...current, [resource.key]: item }));
      setForms((current) => ({ ...current, [resource.key]: resource.toForm(item) }));
      setStatus({ kind: "idle", text: "" });
    }

    function resetForm(resource) {
      setSelectedRows((current) => ({ ...current, [resource.key]: null }));
      setForms((current) => ({ ...current, [resource.key]: { ...resource.empty } }));
      setStatus({ kind: "idle", text: "" });
    }

    async function save(resource) {
      try {
        const payload = resource.toPayload(forms[resource.key]);
        const selectedRow = selectedRows[resource.key];
        if (!selectedRow) {
          await api.post(resource.path, payload);
          setStatus({ kind: "ok", text: resource.title + " criado com sucesso." });
        } else {
          await api.put(resource.updatePath(selectedRow), payload);
          setStatus({ kind: "ok", text: resource.title + " atualizado com sucesso." });
        }
        await loadAll();
        resetForm(resource);
      } catch (error) {
        setStatus({ kind: "error", text: error.message });
      }
    }

    async function remove(resource) {
      try {
        const selectedRow = selectedRows[resource.key];
        if (!selectedRow) {
          setStatus({ kind: "error", text: "Selecione um registro para excluir." });
          return;
        }
        await api.del(resource.deletePath(selectedRow));
        await loadAll();
        resetForm(resource);
        setStatus({ kind: "ok", text: resource.title + " removido com sucesso." });
      } catch (error) {
        setStatus({ kind: "error", text: error.message });
      }
    }

    return e("div", { className: "app-shell" }, [
      e(Hero, { key: "hero", totalSections: resources.length }),
      e("div", { className: "layout", key: "layout" }, [
        e(Sidebar, { key: "sidebar", active, setActive }),
        e("main", { className: "main-panel", key: "main" }, [
          e(ResourceView, {
            key: activeResource.key,
            resource: activeResource,
            records: records[activeResource.key] || [],
            dependencies,
            selectedId: selectedRows[activeResource.key] ? activeResource.getId(selectedRows[activeResource.key]) : null,
            form: forms[activeResource.key],
            status,
            onSelect: selectRecord,
            onReset: resetForm,
            onSave: save,
            onDelete: remove,
            onChange: updateForm,
            onReload: loadAll
          })
        ])
      ])
    ]);
  }

  function Hero(props) {
    return e("section", { className: "hero" }, [
      e("img", { key: "img", src: "/assets/home", alt: "Event background" }),
      e("div", { className: "hero-content", key: "content" }, [
        e("span", { className: "eyebrow", key: "eyebrow" }, "BDProj Web Admin"),
        e("h1", { key: "title" }, "Complete event schema, now with the missing relations."),
        e("p", { key: "copy" }, "This React frontend now manages the core entities plus the remaining relationship tables ORGANIZA, PRESTIGIA, and REQUER on top of the same Java and MySQL backend."),
        e("div", { className: "hero-stats", key: "stats" }, [
          e("div", { className: "stat", key: "s1" }, [e("strong", { key: "v" }, String(props.totalSections)), e("span", { key: "l" }, "sections")]),
          e("div", { className: "stat", key: "s2" }, [e("strong", { key: "v" }, "MySQL"), e("span", { key: "l" }, "container-backed")]),
          e("div", { className: "stat", key: "s3" }, [e("strong", { key: "v" }, "React"), e("span", { key: "l" }, "single-page UI")])
        ])
      ])
    ]);
  }

  function Sidebar(props) {
    return e("aside", { className: "sidebar" }, [
      e("h2", { key: "title" }, "Collections"),
      ...resources.map((resource) =>
        e("button", {
          key: resource.key,
          className: "nav-button" + (props.active === resource.key ? " active" : ""),
          onClick: () => props.setActive(resource.key)
        }, [
          e("strong", { key: "t" }, resource.title),
          e("small", { key: "s" }, resource.subtitle)
        ])
      )
    ]);
  }

  function ResourceView(props) {
    const resource = props.resource;
    return e("section", { className: "entity-card" }, [
      e("div", { className: "panel-banner", key: "banner" }, [
        e("img", { key: "img", src: resource.image, alt: resource.title }),
        e("div", { className: "copy", key: "copy" }, [
          e("span", { className: "eyebrow", key: "eyebrow" }, resource.listLabel),
          e("h2", { key: "title" }, resource.title),
          e("p", { key: "subtitle" }, resource.subtitle)
        ])
      ]),
      e("div", { className: "panel-grid", key: "grid" }, [
        e(FormCard, {
          key: "form",
          resource,
          form: props.form,
          dependencies: props.dependencies,
          selectedId: props.selectedId,
          onChange: props.onChange,
          onSave: props.onSave,
          onDelete: props.onDelete,
          onReset: props.onReset,
          onReload: props.onReload,
          status: props.status
        }),
        e(TableCard, {
          key: "table",
          resource,
          records: props.records,
          selectedId: props.selectedId,
          onSelect: props.onSelect
        })
      ])
    ]);
  }

  function FormCard(props) {
    const resource = props.resource;
    return e("div", { className: "form-wrap" }, [
      e("h3", { className: "card-title", key: "title" }, props.selectedId == null ? "Create record" : "Edit record"),
      e("div", { className: "form-grid", key: "grid" },
        resource.fields.map((field) =>
          e(FormField, {
            key: field.key,
            field,
            value: props.form[field.key] ?? "",
            dependencies: props.dependencies,
            onChange: (value) => props.onChange(resource.key, field.key, value)
          })
        )
      ),
      e("div", { className: "actions", key: "actions" }, [
        e("button", { className: "primary", key: "save", onClick: () => props.onSave(resource) }, props.selectedId == null ? "Create" : "Update"),
        e("button", { className: "secondary", key: "reset", onClick: () => props.onReset(resource) }, "Clear"),
        e("button", { className: "secondary", key: "reload", onClick: props.onReload }, "Reload data"),
        e("button", { className: "danger", key: "delete", onClick: () => props.onDelete(resource) }, "Delete")
      ]),
      props.status.text ? e("div", { className: "status" + (props.status.kind === "error" ? " error" : ""), key: "status" }, props.status.text) : null
    ]);
  }

  function FormField(props) {
    const field = props.field;
    const className = "field" + (field.full ? " full" : "");
    let control;

    if (field.type === "textarea") {
      control = e("textarea", {
        value: props.value,
        onChange: (event) => props.onChange(event.target.value)
      });
    } else if (field.type === "select") {
      const options = props.dependencies[field.optionsFrom] || [];
      control = e("select", {
        value: props.value,
        onChange: (event) => props.onChange(event.target.value)
      }, [
        e("option", { key: "empty", value: "" }, "Select"),
        ...options.map((item) => e("option", {
          key: String(item[field.optionValue]),
          value: String(item[field.optionValue])
        }, field.optionLabel(item)))
      ]);
    } else {
      control = e("input", {
        type: field.type === "number" ? "number" : field.type === "decimal" ? "number" : field.type === "date" ? "date" : field.type === "time" ? "time" : "text",
        step: field.type === "decimal" ? "0.01" : undefined,
        value: props.value,
        onChange: (event) => props.onChange(event.target.value)
      });
    }

    return e("div", { className, key: field.key }, [
      e("label", { key: "label" }, field.label),
      control
    ]);
  }

  function TableCard(props) {
    return e("div", { className: "table-wrap" }, [
      e("div", { className: "toolbar", key: "toolbar" }, [
        e("div", { key: "copy" }, [
          e("strong", { key: "title" }, "Live rows"),
          e("span", { key: "subtitle" }, "Click a row to load it into the form.")
        ]),
        e("span", { key: "count" }, String(props.records.length) + " rows")
      ]),
      props.records.length === 0
        ? e("div", { className: "empty", key: "empty" }, "No rows yet.")
        : e("table", { key: "table" }, [
          e("thead", { key: "thead" }, e("tr", {}, props.resource.columns.map((column) => e("th", { key: column.label }, column.label)))),
          e("tbody", { key: "tbody" },
            props.records.map((item) =>
              e("tr", {
                key: props.resource.getId(item),
                className: props.selectedId === props.resource.getId(item) ? "selected" : "",
                onClick: () => props.onSelect(props.resource, item)
              }, props.resource.columns.map((column) => e("td", { key: column.label }, String(column.render(item) ?? ""))))
            )
          )
        ])
    ]);
  }

  ReactDOM.createRoot(document.getElementById("root")).render(e(App));
})();
