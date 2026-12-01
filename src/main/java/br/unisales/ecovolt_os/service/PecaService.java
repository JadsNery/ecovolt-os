package br.unisales.ecovolt_os.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.unisales.ecovolt_os.datastructures.TabelaHashPecas;
import br.unisales.ecovolt_os.model.Peca;
import br.unisales.ecovolt_os.repository.PecaRepository;

@Service
public class PecaService {

    private final PecaRepository pecaRepository;
    private final TabelaHashPecas cacheHashPecas = new TabelaHashPecas(101); // Número primo reduz colisões

    public PecaService(PecaRepository pecaRepository) {
        this.pecaRepository = pecaRepository;
    }

    public List<Peca> listarTodas() {
        return pecaRepository.findAll();
    }

    public Optional<Peca> buscarPorId(Long id) {
        return pecaRepository.findById(id);
    }

    /**
     * Consulta rápida O(1) utilizando a Tabela Hash em memória.
     */
    public Peca buscarPorNomeRapido(String nome) {
        if (cacheHashPecas.getTamanho() == 0) {
            pecaRepository.findAll().forEach(cacheHashPecas::inserir);
        }
        return cacheHashPecas.buscarPorNome(nome);
    }

    @Transactional
    public Peca salvar(Peca peca) {
        Peca pecaSalva = pecaRepository.save(peca);
        cacheHashPecas.inserir(pecaSalva); // Mantém a Tabela Hash sincronizada
        return pecaSalva;
    }

    @Transactional
    public void excluir(Long id) {
        pecaRepository.findById(id).ifPresent(peca -> {
            cacheHashPecas.remover(peca.getNome()); // Remove da Tabela Hash ao excluir
            pecaRepository.deleteById(id);
        });
    }
}