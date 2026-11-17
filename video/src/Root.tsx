import { Composition } from "remotion";
import { Presentacion, PRESENTACION_DURATION } from "./Presentacion";
import { Hook } from "./scenes/Hook";
import { Demo, DEMO_DURATION } from "./scenes/Demo";
import { Medico } from "./scenes/Medico";
import { Datos } from "./scenes/Datos";
import { Cierre } from "./scenes/Cierre";
import { Historia, Tarjeta } from "./scenes/Historia";
import { Captura } from "./scenes/Captura";
import { FPS, H, W } from "./theme";

export const RemotionRoot: React.FC = () => {
  const common = { fps: FPS, width: W, height: H } as const;
  return (
    <>
      <Composition id="Presentacion" component={Presentacion} durationInFrames={PRESENTACION_DURATION} {...common} />
      <Composition id="PresentacionVertical" component={Presentacion} durationInFrames={PRESENTACION_DURATION} fps={FPS} width={1080} height={1920} />
      <Composition id="PresentacionEn" component={Presentacion} durationInFrames={PRESENTACION_DURATION} {...common} defaultProps={{ lang: "en" as const }} />
      <Composition id="PresentacionVerticalEn" component={Presentacion} durationInFrames={PRESENTACION_DURATION} fps={FPS} width={1080} height={1920} defaultProps={{ lang: "en" as const }} />
      <Composition id="Historia" component={Historia} durationInFrames={1} fps={FPS} width={1080} height={1920} />
      <Composition id="HistoriaEn" component={Historia} durationInFrames={1} fps={FPS} width={1080} height={1920} defaultProps={{ lang: "en" as const }} />
      <Composition id="Captura" component={Captura} durationInFrames={1} fps={FPS} width={1080} height={1920} defaultProps={{ file: "es-1", l1: "Cada pinchazo," as string, l2: "en dos toques." as string | undefined }} />
      <Composition id="Tarjeta" component={Tarjeta} durationInFrames={1} fps={FPS} width={1200} height={630} />
      <Composition id="TarjetaEn" component={Tarjeta} durationInFrames={1} fps={FPS} width={1200} height={630} defaultProps={{ lang: "en" as const }} />
      <Composition id="Portada" component={Hook} durationInFrames={105} {...common} />
      <Composition id="App" component={Demo} durationInFrames={DEMO_DURATION} {...common} />
      <Composition id="Medico" component={Medico} durationInFrames={160} {...common} />
      <Composition id="Datos" component={Datos} durationInFrames={110} {...common} />
      <Composition id="Cierre" component={Cierre} durationInFrames={200} {...common} />
    </>
  );
};
