import { CSSProperties } from "react";
import { interpolate, useCurrentFrame } from "remotion";
import { EASE_OUT } from "../theme";

/** Entrada de texto: sube, se desenfoca menos y aparece. Pensada para escalonarla (30–80 ms entre piezas). */
export const Reveal: React.FC<{
  at?: number;
  dur?: number;
  y?: number;
  out?: number; // fotograma en que empieza a salir (opcional)
  children: React.ReactNode;
  style?: CSSProperties;
}> = ({ at = 0, dur = 22, y = 36, out, children, style }) => {
  const frame = useCurrentFrame();
  const inn = interpolate(frame, [at, at + dur], [0, 1], {
    extrapolateLeft: "clamp",
    extrapolateRight: "clamp",
    easing: EASE_OUT,
  });
  const outP =
    out === undefined
      ? 0
      : interpolate(frame, [out, out + 14], [0, 1], { extrapolateLeft: "clamp", extrapolateRight: "clamp", easing: EASE_OUT });
  const v = inn * (1 - outP);
  return (
    <div
      style={{
        opacity: v,
        translate: `0px ${(1 - inn) * y - outP * 18}px`,
        filter: `blur(${(1 - v) * 8}px)`,
        willChange: "transform, opacity, filter",
        ...style,
      }}
    >
      {children}
    </div>
  );
};
