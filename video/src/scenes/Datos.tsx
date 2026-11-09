import { AbsoluteFill, interpolate, useCurrentFrame } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Reveal } from "../ui/Reveal";
import { C, EASE_OUT, fontFamily, useIsVertical } from "../theme";

const clamp = { extrapolateLeft: "clamp", extrapolateRight: "clamp" } as const;

export const Datos: React.FC = () => {
  const frame = useCurrentFrame();
  const v = useIsVertical();
  const pop = interpolate(frame, [0, 24], [0, 1], { ...clamp, easing: EASE_OUT });
  const draw = interpolate(frame, [16, 46], [0, 1], { ...clamp, easing: EASE_OUT });
  const tick = interpolate(frame, [40, 62], [0, 1], { ...clamp, easing: EASE_OUT });
  return (
    <AbsoluteFill style={{ fontFamily }}>
      <Backdrop dark shift={900} />
      <AbsoluteFill style={{ alignItems: "center", justifyContent: "center" }}>
        <div style={{ textAlign: "center" }}>
          <svg
            viewBox="0 0 120 140"
            width="190"
            height="222"
            style={{ opacity: pop, scale: String(0.84 + 0.16 * pop), filter: `blur(${(1 - pop) * 10}px)`, marginBottom: 46 }}
          >
            <path
              d="M60 8 L108 26 V68 C108 98 86 122 60 132 C34 122 12 98 12 68 V26 Z"
              fill="rgba(255,255,255,0.10)"
              stroke="#FFFFFF"
              strokeWidth="6"
              strokeLinejoin="round"
              strokeDasharray="420"
              strokeDashoffset={420 - draw * 420}
            />
            <path
              d="M38 70 L54 86 L84 52"
              fill="none"
              stroke="#FFB1C5"
              strokeWidth="10"
              strokeLinecap="round"
              strokeLinejoin="round"
              strokeDasharray="90"
              strokeDashoffset={90 - tick * 90}
            />
          </svg>
          <Reveal at={14} y={44}>
            <div style={{ fontSize: v ? 150 : 138, fontWeight: 800, color: C.white, letterSpacing: "-0.045em", lineHeight: 1.0 }}>
              {v ? <>Tus datos<br />son tuyos.</> : "Tus datos son tuyos."}
            </div>
          </Reveal>
          <Reveal at={30} y={28} style={{ marginTop: 40 }}>
            <div style={{ fontSize: v ? 52 : 50, fontWeight: 600, color: "rgba(255,255,255,0.78)", letterSpacing: "-0.01em", maxWidth: v ? 880 : 1500, margin: "0 auto", lineHeight: 1.3 }}>
              Se guardan en tu móvil. Y una copia de seguridad, cuando quieras.
            </div>
          </Reveal>
        </div>
      </AbsoluteFill>
    </AbsoluteFill>
  );
};
