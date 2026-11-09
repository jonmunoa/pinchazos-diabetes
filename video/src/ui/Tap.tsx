import { interpolate, useCurrentFrame } from "remotion";
import { C, EASE_OUT } from "../theme";

/** El toque del dedo sobre la pantalla: un anillo que se abre. Coordenadas de la grabación (1080×2400). */
export const Tap: React.FC<{ x: number; y: number; at: number; scale: number }> = ({ x, y, at, scale }) => {
  const frame = useCurrentFrame() - at;
  if (frame < -2 || frame > 22) return null;
  const p = interpolate(frame, [0, 18], [0, 1], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: EASE_OUT });
  const press = interpolate(frame, [-2, 0, 6], [0, 1, 0], { extrapolateLeft: "clamp", extrapolateRight: "clamp" });
  const size = 150 * scale;
  return (
    <div style={{ position: "absolute", left: x * scale, top: y * scale, width: 0, height: 0, pointerEvents: "none" }}>
      <div
        style={{
          position: "absolute",
          width: size * (0.4 + p * 1.1),
          height: size * (0.4 + p * 1.1),
          left: -(size * (0.4 + p * 1.1)) / 2,
          top: -(size * (0.4 + p * 1.1)) / 2,
          borderRadius: "50%",
          border: `${Math.max(2, 5 * scale)}px solid rgba(138,40,70,${0.55 * (1 - p)})`,
          background: `rgba(138,40,70,${0.16 * (1 - p)})`,
        }}
      />
      <div
        style={{
          position: "absolute",
          width: size * 0.34,
          height: size * 0.34,
          left: -(size * 0.34) / 2,
          top: -(size * 0.34) / 2,
          borderRadius: "50%",
          background: C.white,
          boxShadow: "0 2px 10px rgba(18,28,52,0.35)",
          opacity: press * 0.95,
          scale: String(0.8 + press * 0.3),
        }}
      />
    </div>
  );
};
