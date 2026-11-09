import { AbsoluteFill, Img, interpolate, staticFile, useCurrentFrame } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Reveal } from "../ui/Reveal";
import { C, EASE_OUT, fontFamily, useIsVertical } from "../theme";

const clamp = { extrapolateLeft: "clamp", extrapolateRight: "clamp" } as const;

export const Cierre: React.FC = () => {
  const frame = useCurrentFrame();
  const v = useIsVertical();
  const icon = interpolate(frame, [0, 28], [0, 1], { ...clamp, easing: EASE_OUT });
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop shift={1100} />
      <AbsoluteFill style={{ alignItems: "center", justifyContent: "center" }}>
        <div style={{ textAlign: "center" }}>
          <div
            style={{
              width: 220,
              height: 220,
              margin: "0 auto 48px",
              borderRadius: 52,
              overflow: "hidden",
              opacity: icon,
              scale: String(0.8 + icon * 0.2),
              filter: `blur(${(1 - icon) * 10}px)`,
              boxShadow: "0 50px 90px -24px rgba(16,90,140,0.6), 0 0 0 1px rgba(255,255,255,0.5)",
            }}
          >
            <Img src={staticFile("icono.png")} style={{ width: "100%", height: "100%" }} />
          </div>
          <Reveal at={10} y={40}>
            <div style={{ fontSize: v ? 164 : 176, fontWeight: 800, color: C.ink, letterSpacing: "-0.05em", lineHeight: 1.0 }}>Pinchazos</div>
          </Reveal>
          <Reveal at={22} y={28} style={{ marginTop: 30 }}>
            <div style={{ fontSize: v ? 52 : 58, fontWeight: 700, color: C.burgundy, letterSpacing: "-0.02em" }}>
              Cada pinchazo, en dos toques.
            </div>
          </Reveal>
          <Reveal at={36} y={20} style={{ marginTop: 34 }}>
            <div style={{ display: "inline-flex", gap: 18 }}>
              {["Gratis", "Para Android"].map((t) => (
                <div
                  key={t}
                  style={{
                    fontSize: 36,
                    fontWeight: 700,
                    color: C.ink,
                    background: "rgba(255,255,255,0.78)",
                    padding: "14px 34px",
                    borderRadius: 40,
                    boxShadow: "0 10px 24px -12px rgba(16,60,100,0.35)",
                  }}
                >
                  {t}
                </div>
              ))}
            </div>
          </Reveal>
          <Reveal at={50} y={28} style={{ marginTop: 30 }}>
            <div
              style={{
                display: "inline-flex",
                alignItems: "center",
                gap: 24,
                background: C.ink,
                color: C.white,
                padding: "22px 52px 22px 40px",
                borderRadius: 28,
                boxShadow: "0 30px 50px -20px rgba(18,28,52,0.6), inset 0 0 0 2px rgba(255,255,255,0.12)",
              }}
            >
              <svg width="58" height="64" viewBox="0 0 58 64">
                <path d="M6 4 L52 32 L6 60 Z" fill="#7ED6F2" stroke="#FFFFFF" strokeWidth="4" strokeLinejoin="round" />
              </svg>
              <div style={{ textAlign: "left", lineHeight: 1.05 }}>
                <div style={{ fontSize: 26, fontWeight: 600, letterSpacing: "0.08em", textTransform: "uppercase", opacity: 0.8 }}>
                  Disponible en
                </div>
                <div style={{ fontSize: 56, fontWeight: 800, letterSpacing: "-0.02em" }}>Google Play</div>
              </div>
            </div>
          </Reveal>
        </div>
      </AbsoluteFill>
      <Reveal at={64} y={10} style={{ position: "absolute", left: v ? 60 : 0, right: v ? 60 : 0, bottom: v ? 360 : 56, textAlign: "center" }}>
        <div style={{ fontSize: 27, fontWeight: 600, color: C.inkSoft, letterSpacing: "0.005em" }}>
          Pinchazos solo anota lo que te pones: no calcula dosis ni sustituye a tu equipo médico.
        </div>
      </Reveal>
    </AbsoluteFill>
  );
};
