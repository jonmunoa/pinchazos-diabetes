import { AbsoluteFill, Img, staticFile } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { C, fontFamily } from "../theme";

/** Imagen fija para una historia de Instagram (1080×1920): se pide gente para probar la app. */
export const Historia: React.FC = () => (
  <AbsoluteFill style={{ fontFamily }}>
    <Backdrop shift={60} />
    <AbsoluteFill style={{ padding: "0 90px", alignItems: "center", justifyContent: "center" }}>
      <div style={{ textAlign: "center", marginTop: -30 }}>
        <div
          style={{
            width: 200,
            height: 200,
            margin: "0 auto 44px",
            borderRadius: 48,
            overflow: "hidden",
            boxShadow: "0 44px 80px -24px rgba(16,90,140,0.6), 0 0 0 1px rgba(255,255,255,0.5)",
          }}
        >
          <Img src={staticFile("icono.png")} style={{ width: "100%", height: "100%" }} />
        </div>
        <div style={{ fontSize: 112, fontWeight: 800, color: C.ink, letterSpacing: "-0.045em", lineHeight: 1.02 }}>
          Busco
          <br />
          <span style={{ color: C.burgundy }}>voluntarios</span>
          <br />
          para probar
          <br />
          mi app
        </div>
        <div style={{ marginTop: 44, fontSize: 44, fontWeight: 600, color: C.inkSoft, lineHeight: 1.3, letterSpacing: "-0.01em" }}>
          Pinchazos: apunta tu insulina
          <br />
          en dos toques. Solo Android.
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
          Mándame un privado
          <br />
          con tu correo de Gmail
        </div>
        <div style={{ marginTop: 44, fontSize: 40, fontWeight: 700, color: C.ink, lineHeight: 1.3 }}>
          ¿Conoces a alguien al que le pueda interesar?
          <br />
          <span style={{ color: C.burgundy }}>Pásale este mensaje</span>
        </div>
      </div>
    </AbsoluteFill>
  </AbsoluteFill>
);
