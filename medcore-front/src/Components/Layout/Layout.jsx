import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import styles from "./Layout.module.css";

const menu = [
  {
    secao: "PACIENTES",
    itens: [{ label: "Listagem de pacientes", to: "/pacientes" }],
  },
  {
    secao: "PROFISSIONAIS",
    itens: [{ label: "Listagem de profissionais", to: "/profissionais" }],
  },
  {
    secao: "CONSULTAS",
    itens: [{ label: "Gerenciar consultas", to: "/consultas" }],
  },
  {
    secao: "QUARTOS E INTERNAÇÕES",
    itens: [
      { label: "Dashboard de leitos", to: "/quartos" },
      { label: "Listagem de internações", to: "/internacoes" },
    ],
  },
  {
    secao: "GESTÃO",
    itens: [{ label: "Indicadores", to: "/indicadores" }],
  },
];

// Telas de cadastro não aparecem no menu: destacam a listagem do seu módulo.
function ativo(path, to) {
  if (to === "/pacientes") return path === "/pacientes" || path === "/cadastro";
  if (to.startsWith("/historico")) return path.startsWith("/historico");
  return path === to || path.startsWith(`${to}/`);
}

const KEY_MENU = "clinicavida:menuAberto";
const MOBILE = 860;

function menuInicial() {
  if (window.innerWidth <= MOBILE) return false;
  try {
    return localStorage.getItem(KEY_MENU) !== "0";
  } catch {
    return true;
  }
}

const dataPorExtenso = new Intl.DateTimeFormat("pt-BR", {
  weekday: "long",
  day: "numeric",
  month: "long",
}).format(new Date());

export default function Layout({ children }) {
  const { pathname } = useLocation();
  const navigate = useNavigate();
  const [termoBusca, setTermoBusca] = useState("");
  const [menuAberto, setMenuAberto] = useState(menuInicial);

  function alternarMenu() {
    const novo = !menuAberto;
    setMenuAberto(novo);
    if (window.innerWidth > MOBILE) {
      try {
        localStorage.setItem(KEY_MENU, novo ? "1" : "0");
      } catch {
        // Preferência apenas visual; segue sem salvar.
      }
    }
  }

  function buscarPaciente(ev) {
    ev.preventDefault();
    const termo = termoBusca.trim();
    navigate(termo ? `/pacientes?busca=${encodeURIComponent(termo)}` : "/pacientes");
    fecharNoMobile();
  }

  function fecharNoMobile() {
    if (window.innerWidth <= MOBILE) setMenuAberto(false);
  }

  return (
    <div className={styles.app}>
      <header className={styles.topbar}>
        <div className={styles.left}>
          <button
            type="button"
            className={styles.btnMenu}
            onClick={alternarMenu}
            aria-label={menuAberto ? "Fechar menu" : "Abrir menu"}
            aria-expanded={menuAberto}
            title={menuAberto ? "Fechar menu" : "Abrir menu"}
          >
            <span />
            <span />
            <span />
          </button>
          <Link to="/pacientes" className={styles.logo}>
            <span className={styles.logoIcon}>
              <svg width="22" height="22" viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M12 21s-7.5-4.6-9.5-9.2C1.2 8.6 3 5 6.5 5c2 0 3.5 1.2 5.5 3.2C14 6.2 15.5 5 17.5 5 21 5 22.8 8.6 21.5 11.8 19.5 16.4 12 21 12 21z"
                  fill="#1352b4"
                />
                <polyline
                  points="5,12.5 9,12.5 10.6,9.2 13.2,15.4 14.8,12.5 19,12.5"
                  fill="none"
                  stroke="#ffffff"
                  strokeWidth="1.7"
                  strokeLinecap="round"
                  strokeLinejoin="round"
                />
              </svg>
            </span>
            <span>ClínicaVida</span>
          </Link>
          <form className={styles.buscaForm} onSubmit={buscarPaciente} role="search">
            <input
              className={styles.busca}
              placeholder="Buscar paciente, CPF ou prontuário"
              aria-label="Buscar paciente, CPF ou prontuário"
              value={termoBusca}
              onChange={(e) => setTermoBusca(e.target.value)}
            />
            <button type="submit" className={styles.btnBusca} aria-label="Buscar" title="Buscar">
              <svg
                width="16"
                height="16"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2.2"
                strokeLinecap="round"
                strokeLinejoin="round"
                aria-hidden="true"
              >
                <circle cx="11" cy="11" r="7" />
                <line x1="16.5" y1="16.5" x2="21" y2="21" />
              </svg>
            </button>
          </form>
        </div>
        <div className={styles.user}>
          <div className={styles.userInfo}>
            <strong>MedCore</strong>
            <span>{dataPorExtenso}</span>
          </div>
        </div>
      </header>

      <div className={styles.body}>
        {menuAberto && (
          <div className={styles.fundoMenu} onClick={() => setMenuAberto(false)} />
        )}
        <aside
          className={
            menuAberto ? styles.sidebar : `${styles.sidebar} ${styles.sidebarFechada}`
          }
        >
          {menu.map((bloco) => (
            <div key={bloco.secao} className={styles.bloco}>
              <div className={styles.secao}>{bloco.secao}</div>
              {bloco.itens.map((item) => (
                <Link
                  key={item.to}
                  to={item.to}
                  onClick={fecharNoMobile}
                  className={
                    ativo(pathname, item.to)
                      ? `${styles.item} ${styles.itemAtivo}`
                      : styles.item
                  }
                >
                  {item.label}
                </Link>
              ))}
            </div>
          ))}
        </aside>
        <main className={styles.conteudo}>{children}</main>
      </div>
    </div>
  );
}