import { Composition } from "remotion";
import { Presentacion, PRESENTACION_DURATION } from "./Presentacion";
import { Hook } from "./scenes/Hook";
import { Demo, DEMO_DURATION } from "./scenes/Demo";
import { Medico } from "./scenes/Medico";
import { Idiomas } from "./scenes/Idiomas";
import { Datos } from "./scenes/Datos";
import { Cierre } from "./scenes/Cierre";
import { FPS, H, W } from "./theme";

export const RemotionRoot: React.FC = () => {
  const common = { fps: FPS, width: W, height: H } as const;
  return (
    <>
      <Composition id="Presentacion" component={Presentacion} durationInFrames={PRESENTACION_DURATION} {...common} />
      <Composition id="Portada" component={Hook} durationInFrames={105} {...common} />
      <Composition id="App" component={Demo} durationInFrames={DEMO_DURATION} {...common} />
      <Composition id="Medico" component={Medico} durationInFrames={160} {...common} />
      <Composition id="Idiomas" component={Idiomas} durationInFrames={170} {...common} />
      <Composition id="Datos" component={Datos} durationInFrames={110} {...common} />
      <Composition id="Cierre" component={Cierre} durationInFrames={170} {...common} />
    </>
  );
};
