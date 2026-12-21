import { AuthApiService } from '../../services/AuthApiService';
import { CompetenciaApiService } from '../../services/CompetenciaApiService';
import { CadastroCompetenciasController } from '../../controllers/CadastroCompetenciasController';

const controller = new CadastroCompetenciasController(
    new AuthApiService(),
    new CompetenciaApiService()
);
controller.iniciar();
