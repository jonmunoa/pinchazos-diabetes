import { AbsoluteFill, Img, staticFile } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { C, fontFamily } from "../theme";
import { Lang } from "../i18n";

/** Imágenes fijas para pedir gente que pruebe la app: historia (1080×1920) y tarjeta apaisada (1200×630). */
const TX = {
  es: {
    t1: "Busco",
    t2: "voluntarios",
    t3: "para probar",
    t4: "mi app",
    sub1: "Pinchazos: apunta tu insulina",
    sub2: "en dos toques. Solo Android.",
    cta1: "Mándame un privado",
    cta2: "con tu correo de Gmail",
    pass1: "¿Conoces a alguien al que le pueda interesar?",
    pass2: "Pásale este mensaje",
    wideTitle1: "Busco voluntarios",
    wideTitle2: "para probar mi app",
  },
  en: {
    t1: "Looking for",
    t2: "testers",
    t3: "for my app",
    t4: "",
    sub1: "Pinchazos: log your insulin",
    sub2: "in two taps. Android only.",
    cta1: "Send me a DM",
    cta2: "with your Gmail address",
    pass1: "Know someone who might be interested?",
    pass2: "Pass it on",
    wideTitle1: "Looking for testers",
    wideTitle2: "for my app",
  },
};

const Icon: React.FC<{ size: number; radius: number }> = ({ size, radius }) => (
  <div
    style={{
      width: size,
      height: size,
      borderRadius: radius,
      overflow: "hidden",
      flexShrink: 0,
      boxShadow: "0 44px 80px -24px rgba(16,90,140,0.6), 0 0 0 1px rgba(255,255,255,0.5)",
    }}
  >
    <Img src={staticFile("icono.png")} style={{ width: "100%", height: "100%" }} />
  </div>
);

export const Historia: React.FC<{ lang?: Lang }> = ({ lang = "es" }) => {
  const t = TX[lang];
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={60} />
      <AbsoluteFill style={{ padding: "0 90px", alignItems: "center", justifyContent: "center" }}>
        <div style={{ textAlign: "center", marginTop: -30 }}>
          <div style={{ margin: "0 auto 44px", width: 200 }}>
            <Icon size={200} radius={48} />
          </div>
          <div style={{ fontSize: 112, fontWeight: 800, color: C.ink, letterSpacing: "-0.045em", lineHeight: 1.02 }}>
            {t.t1}
            <br />
            <span style={{ color: C.burgundy }}>{t.t2}</span>
            <br />
            {t.t3}
            {t.t4 && <br />}
            {t.t4}
          </div>
          <div style={{ marginTop: 44, fontSize: 44, fontWeight: 600, color: C.inkSoft, lineHeight: 1.3, letterSpacing: "-0.01em" }}>
            {t.sub1}
            <br />
            {t.sub2}
          </div>
          <div
            style={{
              marginTop: 56,
              display: "inline-block",
              background: C.burgundy,
              color: C.white,
              fontSize: 44,
              fontWeight: 800,
              letterSpacing: "-0.01em",
              lineHeight: 1.25,
              padding: "28px 52px",
              borderRadius: 40,
              boxShadow: "0 30px 50px -20px rgba(138,40,70,0.7)",
            }}
          >
            {t.cta1}
            <br />
            {t.cta2}
          </div>
          <div style={{ marginTop: 44, fontSize: 40, fontWeight: 700, color: C.ink, lineHeight: 1.3 }}>
            {t.pass1}
            <br />
            <span style={{ color: C.burgundy }}>{t.pass2}</span>
          </div>
        </div>
      </AbsoluteFill>
    </AbsoluteFill>
  );
};

/** Tarjeta apaisada para X/Twitter, Reddit, Facebook o Discord (1200×630). */
export const Tarjeta: React.FC<{ lang?: Lang }> = ({ lang = "es" }) => {
  const t = TX[lang];
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={60} />
      <AbsoluteFill style={{ flexDirection: "row", alignItems: "center", padding: "0 76px", gap: 56 }}>
        <Icon size={230} radius={54} />
        <div>
          <div style={{ fontSize: 66, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.04 }}>
            {t.wideTitle1}
            <br />
            <span style={{ color: C.burgundy }}>{t.wideTitle2}</span>
          </div>
          <div style={{ marginTop: 20, fontSize: 29, fontWeight: 600, color: C.inkSoft, lineHeight: 1.3 }}>
            {t.sub1}
            <br />
            {t.sub2}
          </div>
          <div
            style={{
              marginTop: 30,
              display: "inline-block",
              background: C.burgundy,
              color: C.white,
              fontSize: 30,
              fontWeight: 800,
              padding: "16px 34px",
              borderRadius: 28,
              boxShadow: "0 20px 36px -16px rgba(138,40,70,0.7)",
            }}
          >
            {t.cta1} {t.cta2}
          </div>
        </div>
      </AbsoluteFill>
    </AbsoluteFill>
  );
};
