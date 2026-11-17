import { AbsoluteFill, Img, staticFile } from "remotion";
import { Backdrop } from "../ui/Backdrop";
import { Phone } from "../ui/Phone";
import { C, fontFamily } from "../theme";

/** Captura para la ficha de Play: 1080×1920 (9:16), título arriba y el móvil asomando por abajo. */
export const Captura: React.FC<{ file: string; l1: string; l2?: string }> = ({ file, l1, l2 }) => (
  <AbsoluteFill style={{ fontFamily }}>
    <Backdrop shift={200} />
    <div style={{ position: "absolute", left: 60, right: 60, top: 120, textAlign: "center" }}>
      <div style={{ fontSize: 88, fontWeight: 800, color: C.ink, letterSpacing: "-0.04em", lineHeight: 1.04 }}>
        {l1}
        {l2 && (
          <>
            <br />
            <span style={{ color: C.burgundy }}>{l2}</span>
          </>
        )}
      </div>
    </div>
    <div style={{ position: "absolute", left: 540 - 332, top: 500 }}>
      <Phone width={620}>
        <Img src={staticFile(`store/${file}.png`)} style={{ width: "100%", height: "100%", objectFit: "cover" }} />
      </Phone>
    </div>
  </AbsoluteFill>
);
