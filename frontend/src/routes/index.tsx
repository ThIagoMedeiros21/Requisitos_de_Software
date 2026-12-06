import { createBrowserRouter, Navigate, useLocation, useParams } from 'react-router';
import { AdminShell } from '../components/layout/AdminShell';
import { AppShell } from '../components/layout/AppShell';
import { ErrorFallback } from '../components/layout/ErrorFallback';
import { RouteLoading } from '../components/layout/RouteLoading';
import { exigirAutenticacao } from '../features/auth/api/authApi';
import { ProtectedRoute } from '../features/auth/components/ProtectedRoute';

function RedirecionarPerfilPorId() {
  const { id } = useParams();
  return <Navigate to={`/comunidade/perfil/${encodeURIComponent(id ?? '')}`} replace />;
}

function RedirecionarComSearch({ destino }: { destino: string }) {
  const { search } = useLocation();
  return <Navigate to={`${destino}${search}`} replace />;
}

function RedirecionarProdutoParaCatalogo() {
  const { produtoId } = useParams();
  return <Navigate to={`/catalogo/${encodeURIComponent(produtoId ?? '')}`} replace />;
}

function RedirecionarPedidoParaPedidos() {
  const { pedidoId } = useParams();
  return <Navigate to={`/pedidos/${encodeURIComponent(pedidoId ?? '')}`} replace />;
}

function RedirecionarWishlistPublica() {
  const { token } = useParams();
  return <Navigate to={`/loja/wishlist/publica/${encodeURIComponent(token ?? '')}`} replace />;
}

export const rotas = [
  {
    path: '/adm',
    Component: AdminShell,
    ErrorBoundary: ErrorFallback,
    HydrateFallback: RouteLoading,
    children: [
      {
        Component: ProtectedRoute,
        ErrorBoundary: ErrorFallback,
        loader: exigirAutenticacao,
        children: [
          { index: true, element: <Navigate to="/adm/aberturas" replace /> },
          {
            path: 'aberturas',
            lazy: async () => ({
              Component: (await import('../features/adm/openings/pages/AdminOpeningsPage'))
                .AdminOpeningsPage,
            }),
          },
          {
            path: 'abertura/pesquisa',
            element: <Navigate to="/adm/aberturas" replace />,
          },
          {
            path: 'catalogo',
            lazy: async () => ({
              Component: (await import('../features/adm/catalog/pages/AdminCatalogPage'))
                .AdminCatalogPage,
            }),
          },
          {
            path: 'pedidos',
            lazy: async () => ({
              Component: (await import('../features/adm/orders/pages/AdminOrdersPage')).AdminOrdersPage,
            }),
          },
          {
            path: 'pedidos/:numero',
            lazy: async () => ({
              Component: (await import('../features/adm/orders/pages/AdminOrderDetailPage'))
                .AdminOrderDetailPage,
            }),
          },
          {
            path: 'dashboard',
            lazy: async () => ({
              Component: (await import('../features/adm/dashboard/pages/AdminDashboardPage')).AdminDashboardPage,
            }),
          },
          {
            path: 'dashboard/snapshots',
            lazy: async () => ({
              Component: (await import('../features/adm/dashboard/pages/AdminSnapshotsPage')).AdminSnapshotsPage,
            }),
          },
          {
            path: 'avise-me',
            lazy: async () => ({
              Component: (await import('../features/adm/aviseme/pages/AdminAviseMePage')).AdminAviseMePage,
            }),
          },
        ],
      },
    ],
  },
  {
    path: '/',
    Component: AppShell,
    ErrorBoundary: ErrorFallback,
    HydrateFallback: RouteLoading,
    children: [
      // Rotas públicas da Vitrine, Catálogo Unificado, Carrinho e Autenticação
      {
        index: true,
        lazy: async () => {
          const [{ HomePage }, { carregarVitrinePublica }] = await Promise.all([
            import('../features/store/home/pages/HomePage'),
            import('../features/store/checkout/api/storeQueries'),
          ]);
          return { Component: HomePage, loader: carregarVitrinePublica };
        },
      },
      { path: 'inicio', element: <Navigate to="/" replace /> },
      {
        path: 'catalogo',
        lazy: async () => {
          const [{ StoreCatalogPage }, { carregarCatalogoLoja }] = await Promise.all([
            import('../features/store/checkout/pages/StoreCatalogPage'),
            import('../features/store/checkout/api/storeQueries'),
          ]);
          return { Component: StoreCatalogPage, loader: carregarCatalogoLoja };
        },
      },
      {
        path: 'catalogo/:produtoId',
        lazy: async () => {
          const [{ ProductDetailPage }, { carregarProdutoLoja }] = await Promise.all([
            import('../features/store/checkout/pages/ProductDetailPage'),
            import('../features/store/checkout/api/storeQueries'),
          ]);
          return { Component: ProductDetailPage, loader: carregarProdutoLoja };
        },
      },
      {
        path: 'carta-especial/saulo',
        lazy: async () => ({
          Component: (await import('../features/store/home/pages/SauloEasterEggDetailPage'))
            .SauloEasterEggDetailPage,
        }),
      },
      {
        path: 'carrinho',
        lazy: async () => {
          const [{ CartPage }, { carregarCarrinho }] = await Promise.all([
            import('../features/store/checkout/pages/CartPage'),
            import('../features/store/checkout/api/storeQueries'),
          ]);
          return { Component: CartPage, loader: carregarCarrinho };
        },
      },
      {
        path: 'login',
        lazy: async () => ({
          Component: (await import('../features/auth/pages/LoginPage')).LoginPage,
        }),
      },
      {
        path: 'cadastro',
        lazy: async () => ({
          Component: (await import('../features/auth/pages/RegisterPage')).RegisterPage,
        }),
      },

      // Aliases públicos preservados (/loja/* e /comunidade/avaliacoes*)
      { path: 'loja', element: <Navigate to="/catalogo" replace /> },
      { path: 'loja/catalogo', element: <RedirecionarComSearch destino="/catalogo" /> },
      { path: 'loja/produtos/:produtoId', Component: RedirecionarProdutoParaCatalogo },
      { path: 'loja/carrinho', element: <Navigate to="/carrinho" replace /> },
      {
        path: 'loja/wishlist/publica/:token',
        lazy: async () => {
          const [{ SharedWishlistPage }, { carregarWishlistPublica }] = await Promise.all([
            import('../features/store/wishlist/pages/SharedWishlistPage'),
            import('../features/store/wishlist/api/wishlistQueries'),
          ]);
          return { Component: SharedWishlistPage, loader: carregarWishlistPublica };
        },
      },
      { path: 'wishlist/publica/:token', Component: RedirecionarWishlistPublica },
      { path: 'wishlist', element: <Navigate to="/loja/wishlist" replace /> },
      { path: 'comunidade/avaliacoes', element: <RedirecionarComSearch destino="/catalogo" /> },
      { path: 'comunidade/avaliacoes/:produtoId', Component: RedirecionarProdutoParaCatalogo },
      {
        path: 'comunidade/avaliacao-produto/pesquisa',
        element: <Navigate to="/catalogo" replace />,
      },

      // Rotas protegidas (Checkout, Pedidos e Comunidade)
      {
        Component: ProtectedRoute,
        ErrorBoundary: ErrorFallback,
        loader: exigirAutenticacao,
        children: [
          {
            path: 'checkout',
            lazy: async () => {
              const [{ CheckoutPage }, { carregarCheckout }] = await Promise.all([
                import('../features/store/checkout/pages/CheckoutPage'),
                import('../features/store/checkout/api/storeQueries'),
              ]);
              return { Component: CheckoutPage, loader: carregarCheckout };
            },
          },
          {
            path: 'pedidos',
            lazy: async () => {
              const [{ MyOrdersPage }, { carregarMeusPedidos }] = await Promise.all([
                import('../features/store/checkout/pages/MyOrdersPage'),
                import('../features/store/checkout/api/storeQueries'),
              ]);
              return { Component: MyOrdersPage, loader: carregarMeusPedidos };
            },
          },
          {
            path: 'pedidos/:pedidoId',
            lazy: async () => {
              const [{ OrderTrackingPage }, { carregarDetalhePedido }] = await Promise.all([
                import('../features/store/checkout/pages/OrderTrackingPage'),
                import('../features/store/checkout/api/storeQueries'),
              ]);
              return { Component: OrderTrackingPage, loader: carregarDetalhePedido };
            },
          },
          { path: 'loja/checkout', element: <RedirecionarComSearch destino="/checkout" /> },
          { path: 'loja/pedidos', element: <Navigate to="/pedidos" replace /> },
          { path: 'loja/pedidos/:pedidoId', Component: RedirecionarPedidoParaPedidos },
          {
            path: 'loja/recomendacoes',
            lazy: async () => {
              const [{ RecommendationsPage }, { carregarRecomendacoes }] = await Promise.all([
                import('../features/store/recommendations/pages/RecommendationsPage'),
                import('../features/store/recommendations/api/recommendationsQueries'),
              ]);
              return { Component: RecommendationsPage, loader: carregarRecomendacoes };
            },
          },
          {
            path: 'loja/wishlist',
            lazy: async () => {
              const [{ MyWishlistPage }, { carregarMinhaWishlist }] = await Promise.all([
                import('../features/store/wishlist/pages/MyWishlistPage'),
                import('../features/store/wishlist/api/wishlistQueries'),
              ]);
              return { Component: MyWishlistPage, loader: carregarMinhaWishlist };
            },
          },
          {
            path: 'notificacoes',
            lazy: async () => ({
              Component: (await import('../features/aviseme/pages/NotificationsPage')).NotificationsPage,
            }),
          },

          {
            path: 'comunidade/perfil',
            lazy: async () => {
              const [{ ProfilePage }, { carregarProprioPerfil }] = await Promise.all([
                import('../features/community/profile/pages/ProfilePage'),
                import('../features/community/profile/api/profileQueries'),
              ]);
              return { Component: ProfilePage, loader: carregarProprioPerfil };
            },
          },
          {
            path: 'comunidade/perfil/:id',
            lazy: async () => {
              const [{ ProfilePage }, { carregarPerfilPorId }] = await Promise.all([
                import('../features/community/profile/pages/ProfilePage'),
                import('../features/community/profile/api/profileQueries'),
              ]);
              return { Component: ProfilePage, loader: carregarPerfilPorId };
            },
          },
          {
            path: 'comunidade/colecao',
            lazy: async () => {
              const [{ MyCollectionPage }, { carregarMinhaColecao }] = await Promise.all([
                import('../features/community/collection/pages/MyCollectionPage'),
                import('../features/community/collection/api/collectionQueries'),
              ]);
              return { Component: MyCollectionPage, loader: carregarMinhaColecao };
            },
          },
          {
            path: 'comunidade/decks-favoritos',
            lazy: async () => {
              const [{ FavoriteDecksPage }, { carregarDecksFavoritos }] = await Promise.all([
                import('../features/community/decks/pages/FavoriteDecksPage'),
                import('../features/community/decks/api/decksQueries'),
              ]);
              return { Component: FavoriteDecksPage, loader: carregarDecksFavoritos };
            },
          },
          {
            path: 'comunidade/decks',
            element: <Navigate to="/comunidade/decks-favoritos" replace />,
          },
          {
            path: 'comunidade/amigos',
            lazy: async () => {
              const [{ FriendsNetworkPage }, { carregarRedeAmizades }] = await Promise.all([
                import('../features/community/friends/pages/FriendsNetworkPage'),
                import('../features/community/friends/api/friendsQueries'),
              ]);
              return { Component: FriendsNetworkPage, loader: carregarRedeAmizades };
            },
          },
          {
            path: 'comunidade/colecionadores',
            lazy: async () => {
              const [{ DiscoverCollectorsPage }, { carregarColecionadores }] = await Promise.all([
                import('../features/community/friends/pages/DiscoverCollectorsPage'),
                import('../features/community/friends/api/friendsQueries'),
              ]);
              return { Component: DiscoverCollectorsPage, loader: carregarColecionadores };
            },
          },
          {
            path: 'comunidade/aberturas',
            lazy: async () => {
              const [{ FavoriteOpeningsPage }, { carregarAberturasComunidade }] = await Promise.all(
                [
                  import('../features/community/openings/pages/FavoriteOpeningsPage'),
                  import('../features/community/openings/api/openingsQueries'),
                ],
              );
              return { Component: FavoriteOpeningsPage, loader: carregarAberturasComunidade };
            },
          },

          // Compatibilidade com caminhos legados D5
          {
            path: 'comunidade/abertura-preferida',
            element: <Navigate to="/comunidade/aberturas" replace />,
          },
          {
            path: 'comunidade/abertura-preferida/pesquisa',
            element: <Navigate to="/comunidade/aberturas" replace />,
          },
          {
            path: 'comunidade/abertura-preferida/ranking',
            element: <Navigate to="/comunidade/aberturas" replace />,
          },
          {
            path: 'comunidade/perfil-comunitario/visualizacao',
            element: <Navigate to="/comunidade/perfil" replace />,
          },
          {
            path: 'comunidade/perfil-comunitario/:id/visualizacao',
            Component: RedirecionarPerfilPorId,
          },
          {
            path: 'comunidade/perfil-comunitario/:id/alteracao',
            lazy: async () => {
              const [{ ProfilePage }, { carregarPerfilPorId }] = await Promise.all([
                import('../features/community/profile/pages/ProfilePage'),
                import('../features/community/profile/api/profileQueries'),
              ]);
              return { Component: ProfilePage, loader: carregarPerfilPorId };
            },
          },
          {
            path: 'comunidade/colecao-pessoal/pesquisa',
            element: <Navigate to="/comunidade/colecao" replace />,
          },
          {
            path: 'comunidade/deck-favorito/pesquisa',
            element: <Navigate to="/comunidade/decks-favoritos" replace />,
          },
          {
            path: 'comunidade/amizade/pesquisa',
            element: <Navigate to="/comunidade/amigos" replace />,
          },
          {
            path: 'comunidade/amizade/inclusao',
            element: <Navigate to="/comunidade/colecionadores" replace />,
          },
          {
            path: 'comunidade/amizade/:id/visualizacao',
            element: <Navigate to="/comunidade/amigos" replace />,
          },
        ],
      },
    ],
  },
];

export const roteador = createBrowserRouter(rotas);
