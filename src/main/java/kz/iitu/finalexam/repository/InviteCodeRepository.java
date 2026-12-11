package kz.iitu.finalexam.repository;

import kz.iitu.finalexam.model.user.InviteCode;

/**
 * Хранилище кодов приглашения (идентификатор — сам код).
 */
public interface InviteCodeRepository extends Repository<InviteCode, String> {

    /**
     * Сохранить отметку об использовании кода, только если в хранилище он ещё не использован.
     * Защищает от двух одновременных регистраций по одному коду.
     *
     * @param usedCode код, уже отмеченный использованным ({@link InviteCode#markUsed})
     * @return false, если код успели использовать раньше
     */
    boolean saveUsageIfUnused(InviteCode usedCode);
}
