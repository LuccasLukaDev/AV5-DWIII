package com.autobots.api.catalogo.controles;

import java.util.List;

import com.autobots.comum.dto.EmpresaResumoDTO;
import com.autobots.comum.dto.MercadoriaDTO;
import com.autobots.comum.dto.ServicoDTO;

public record CatalogoEmpresaDTO(EmpresaResumoDTO empresa, List<MercadoriaDTO> mercadorias,
		List<ServicoDTO> servicos) {
}
