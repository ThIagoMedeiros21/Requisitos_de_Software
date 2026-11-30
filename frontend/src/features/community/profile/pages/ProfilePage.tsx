import { useSuspenseQuery } from '@tanstack/react-query';
import { useEffect } from 'react';
import { useLocation, useNavigate, useParams } from 'react-router';
import { CommunitySubNav } from '../../../../components/layout/CommunitySubNav';
import { CollectionSummaryProfileCard } from '../../collection/components/CollectionSummaryProfileCard';
import { FavoriteDecksProfileCard } from '../../decks/components/FavoriteDecksProfileCard';
import { FavoriteOpeningProfileCard } from '../../openings/components/FavoriteOpeningProfileCard';
import { consultaPerfilVisao } from '../api/profileQueries';
import { EditProfileModal } from '../components/EditProfileModal';
import { FavoriteCardsSection } from '../components/FavoriteCardsSection';
import { ProfileHeaderCard } from '../components/ProfileHeaderCard';
import { ProfileWishlistPreview } from '../components/ProfileWishlistPreview';
import { SelectFavoriteCardModal } from '../components/SelectFavoriteCardModal';
import { useProfileUiStore } from '../stores/useProfileUiStore';

export function ProfilePage() {
  const { id } = useParams();
  const { pathname } = useLocation();
  const navegar = useNavigate();
  const rotaAlteracaoDedicada = pathname.endsWith('/alteracao');

  const modalEdicaoAberto = useProfileUiStore((estado) => estado.modalEdicaoAberto);
  const definirAbaAtiva = useProfileUiStore((estado) => estado.definirAbaAtiva);

  useEffect(() => {
    definirAbaAtiva('meu-perfil');
  }, [definirAbaAtiva]);

  const { data: perfil } = useSuspenseQuery(consultaPerfilVisao(id));

  if (rotaAlteracaoDedicada) {
    return (
      <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
        <CommunitySubNav abaAtiva="meu-perfil" />
        <EditProfileModal
          perfil={perfil}
          aberto
          emPagina
          aoFechar={() => navegar(`/comunidade/perfil/${encodeURIComponent(perfil.id)}`)}
        />
      </div>
    );
  }

  return (
    <div className="mx-auto max-w-7xl space-y-space-xl px-margin py-space-lg md:px-margin-lg">
      <CommunitySubNav abaAtiva="meu-perfil" linkVoltarAmigos={!perfil.ehProprietario} />

      <div id="tab-content-perfil" className="space-y-space-xl">
        <ProfileHeaderCard perfil={perfil} />

        <FavoriteCardsSection perfil={perfil} />

        <CollectionSummaryProfileCard perfil={perfil} />

        <div className="grid grid-cols-1 gap-space-md md:grid-cols-2">
          <FavoriteDecksProfileCard perfil={perfil} />
          <ProfileWishlistPreview perfil={perfil} />
        </div>

        <FavoriteOpeningProfileCard perfil={perfil} />
      </div>

      {perfil.ehProprietario && (
        <>
          <EditProfileModal perfil={perfil} aberto={modalEdicaoAberto} />
          <SelectFavoriteCardModal perfil={perfil} />
        </>
      )}
    </div>
  );
}
