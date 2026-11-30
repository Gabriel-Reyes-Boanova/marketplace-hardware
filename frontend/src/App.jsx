import { useCallback, useEffect, useMemo, useState } from 'react'

const navigation = [
  { id: 'products', label: 'Produtos' },
  { id: 'dummyjson', label: 'Importar do DummyJSON' },
  { id: 'orders', label: 'Pedidos' },
  { id: 'categories', label: 'Categorias' },
  { id: 'external', label: 'Catálogo externo' },
  { id: 'users', label: 'Usuários' },
]

async function api(path, options = {}) {
  const response = await fetch(path, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...options.headers,
    },
  })
  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.message || `Erro na API (${response.status})`)
  }
  if (response.status === 204) return null
  return response.json()
}

const money = (amount) => new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
}).format(amount || 0)

export default function App() {
  const [activeTab, setActiveTab] = useState('products')
  const [products, setProducts] = useState([])
  const [catalogProducts, setCatalogProducts] = useState([])
  const [catalogCategories, setCatalogCategories] = useState([])
  const [catalogCategory, setCatalogCategory] = useState('')
  const [selectedCatalogProduct, setSelectedCatalogProduct] = useState(null)
  const [catalogLoading, setCatalogLoading] = useState(false)
  const [externalProducts, setExternalProducts] = useState([])
  const [categories, setCategories] = useState([])
  const [users, setUsers] = useState([])
  const [orders, setOrders] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [nextProducts, nextExternalProducts, nextCategories, nextUsers, nextOrders] = await Promise.all([
        api('/api/products'),
        api('/api/external-products'),
        api('/api/categories'),
        api('/api/users'),
        api('/api/orders'),
      ])
      setProducts(nextProducts)
      setExternalProducts(nextExternalProducts)
      setCategories(nextCategories)
      setUsers(nextUsers)
      setOrders(nextOrders)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  useEffect(() => {
    if (activeTab !== 'dummyjson') return

    let cancelled = false
    async function loadCatalog() {
      setCatalogLoading(true)
      setError('')
      try {
        const [categoryList, catalog] = await Promise.all([
          catalogCategories.length
            ? Promise.resolve(catalogCategories)
            : api('/api/catalog/products/categories'),
          api(`/api/catalog/products${catalogCategory ? `?category=${encodeURIComponent(catalogCategory)}` : ''}`),
        ])
        if (!cancelled) {
          setCatalogCategories(categoryList)
          setCatalogProducts(catalog)
        }
      } catch (requestError) {
        if (!cancelled) setError(`Não foi possível carregar o catálogo DummyJSON: ${requestError.message}`)
      } finally {
        if (!cancelled) setCatalogLoading(false)
      }
    }

    loadCatalog()
    return () => {
      cancelled = true
    }
  }, [activeTab, catalogCategory])

  const sellers = useMemo(() => users.filter((user) => user.active && ['SELLER', 'ADMIN'].includes(user.role)), [users])
  const customers = useMemo(() => users.filter((user) => user.active && user.role === 'CUSTOMER'), [users])

  async function submit(event, path, body, successMessage) {
    event.preventDefault()
    const form = event.currentTarget
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await api(path, { method: 'POST', body: JSON.stringify(body) })
      setNotice(successMessage)
      form.reset()
      await loadData()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setBusy(false)
    }
  }

  async function updateOrder(id, status) {
    setError('')
    try {
      await api(`/api/orders/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      })
      setNotice(`Pedido atualizado para ${status.toLowerCase()}.`)
      await loadData()
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  async function deactivateProduct(id) {
    setError('')
    try {
      await api(`/api/products/${id}`, { method: 'DELETE' })
      setNotice('Produto removido do catálogo.')
      await loadData()
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  async function publishCatalogProduct(event, body) {
    event.preventDefault()
    const form = event.currentTarget
    if (!selectedCatalogProduct) return
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await api(`/api/catalog/products/${selectedCatalogProduct.id}/publish`, {
        method: 'POST',
        body: JSON.stringify(body),
      })
      setNotice(`"${body.title}" foi adicionado à loja.`)
      setSelectedCatalogProduct(null)
      form.reset()
      await loadData()
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setBusy(false)
    }
  }

  const currentLabel = navigation.find((item) => item.id === activeTab)?.label

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <aside className="fixed inset-y-0 left-0 z-10 hidden w-64 flex-col border-r border-slate-200 bg-white p-6 md:flex">
        <a className="mb-12 flex items-center gap-3" href="/">
          <span className="grid h-10 w-10 place-items-center rounded-xl bg-indigo-600 text-lg font-bold text-white">M</span>
          <span className="text-lg font-bold tracking-tight">mercado<span className="text-indigo-600">.</span></span>
        </a>
        <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-widest text-slate-400">Workspace</p>
        <nav className="space-y-1">
          {navigation.map((item, index) => (
            <button
              className={`flex w-full items-center gap-3 rounded-xl px-3 py-3 text-left text-sm font-medium transition ${activeTab === item.id ? 'bg-indigo-50 text-indigo-700' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900'}`}
              key={item.id}
              onClick={() => setActiveTab(item.id)}
            >
              <span className="w-5 text-center text-xs">{String(index + 1).padStart(2, '0')}</span>
              {item.label}
            </button>
          ))}
        </nav>
        <div className="mt-auto rounded-2xl bg-slate-900 p-4 text-white">
          <p className="text-sm font-semibold">Marketplace pronto</p>
          <p className="mt-1 text-xs leading-5 text-slate-400">Gerencie seu catálogo e acompanhe os pedidos em um só lugar.</p>
        </div>
      </aside>

      <main className="md:pl-64">
        <header className="sticky top-0 z-10 flex min-h-20 items-center justify-between border-b border-slate-200 bg-white/90 px-5 backdrop-blur md:px-10">
          <div className="flex items-center gap-5">
            <span className="text-sm text-slate-400">Painel /</span>
            <span className="text-sm font-semibold">{currentLabel}</span>
          </div>
          <div className="flex items-center gap-3">
            <span className="hidden text-sm text-slate-500 sm:block">Visão geral da loja</span>
            <span className="grid h-9 w-9 place-items-center rounded-full bg-indigo-100 text-sm font-bold text-indigo-700">L</span>
          </div>
        </header>

        <div className="border-b border-slate-200 bg-white px-4 py-2 md:hidden">
          <nav className="flex gap-2 overflow-x-auto">
            {navigation.map((item) => (
              <button
                className={`whitespace-nowrap rounded-lg px-3 py-2 text-sm font-medium ${activeTab === item.id ? 'bg-indigo-50 text-indigo-700' : 'text-slate-500'}`}
                key={item.id}
                onClick={() => setActiveTab(item.id)}
              >
                {item.label}
              </button>
            ))}
          </nav>
        </div>

        <div className="mx-auto max-w-7xl px-5 py-8 md:px-10">
          <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
            <div>
              <p className="mb-2 text-sm font-medium text-indigo-600">Bom dia, lojista</p>
              <h1 className="text-3xl font-bold tracking-tight">{currentLabel}</h1>
              <p className="mt-2 text-sm text-slate-500">Acompanhe e gerencie sua operação.</p>
            </div>
            <button className="rounded-xl border border-slate-200 bg-white px-4 py-2.5 text-sm font-semibold text-slate-700 shadow-sm hover:bg-slate-50" onClick={loadData}>
              Atualizar dados
            </button>
          </div>

          {(error || notice) && (
            <div className={`mb-6 rounded-xl border px-4 py-3 text-sm ${error ? 'border-rose-200 bg-rose-50 text-rose-700' : 'border-emerald-200 bg-emerald-50 text-emerald-700'}`}>
              {error || notice}
            </div>
          )}

          <section className="mb-8 grid gap-4 sm:grid-cols-2 xl:grid-cols-4 2xl:grid-cols-5">
            <Metric label="Produtos ativos" value={products.length} detail="No catálogo" />
            <Metric label="Categorias" value={categories.length} detail="Organizando produtos" />
            <Metric label="Pedidos" value={orders.length} detail="Todos os status" />
            <Metric label="Usuários" value={users.length} detail="Clientes e vendedores" />
            <Metric label="Referências externas" value={externalProducts.length} detail="Catálogo importado" />
          </section>

          {loading ? (
            <div className="rounded-2xl border border-slate-200 bg-white p-12 text-center text-sm text-slate-500">Carregando dados da loja...</div>
          ) : (
            <>
              {activeTab === 'products' && (
                <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_340px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <SectionHeading title="Catálogo" subtitle={`${products.length} produtos disponíveis`} />
                    {products.length === 0 ? <EmptyState text="Ainda não há produtos publicados." /> : (
                      <div className="mt-5 grid gap-4 sm:grid-cols-2">
                        {products.map((product) => (
                          <article className="overflow-hidden rounded-xl border border-slate-200" key={product.id}>
                            {product.imageUrl ? (
                              <img className="h-40 w-full bg-slate-100 object-cover" src={product.imageUrl} alt={product.title} />
                            ) : (
                              <div className="grid h-40 place-items-center bg-slate-100 text-sm text-slate-400">Sem imagem</div>
                            )}
                            <div className="p-4">
                              <div className="flex items-start justify-between gap-3">
                                <h2 className="font-semibold">{product.title}</h2>
                                <span className="whitespace-nowrap font-bold text-indigo-700">{money(product.price)}</span>
                              </div>
                              <p className="mt-2 line-clamp-2 min-h-10 text-sm text-slate-500">{product.description || 'Sem descrição.'}</p>
                              <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-3 text-xs text-slate-500">
                                <span>Estoque: {product.stockQuantity}</span>
                                <span>{product.sellerName}</span>
                              </div>
                              <button className="mt-3 text-xs font-semibold text-rose-600 hover:text-rose-800" onClick={() => deactivateProduct(product.id)}>Desativar produto</button>
                            </div>
                          </article>
                        ))}
                      </div>
                    )}
                  </section>
                  <ProductForm sellers={sellers} externalProducts={externalProducts} busy={busy} onSubmit={(event, body) => submit(event, '/api/products', body, 'Produto criado com sucesso.')} />
                </div>
              )}

              {activeTab === 'dummyjson' && (
                <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_360px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <div className="flex flex-wrap items-end justify-between gap-4">
                      <SectionHeading title="Catálogo DummyJSON" subtitle={`${catalogProducts.length} produtos disponíveis para importar`} />
                      <label className="block min-w-48 space-y-1.5">
                        <span className="text-sm font-medium text-slate-700">Filtrar por categoria</span>
                        <select
                          className={inputClass}
                          value={catalogCategory}
                          onChange={(event) => {
                            setCatalogCategory(event.target.value)
                            setSelectedCatalogProduct(null)
                          }}
                        >
                          <option value="">Todas as categorias</option>
                          {catalogCategories.map((category) => <option key={category} value={category}>{formatCategory(category)}</option>)}
                        </select>
                      </label>
                    </div>
                    {catalogLoading ? (
                      <div className="py-16 text-center text-sm text-slate-500">Carregando produtos e imagens...</div>
                    ) : catalogProducts.length === 0 ? (
                      <EmptyState text="Não há produtos nesta categoria." />
                    ) : (
                      <div className="mt-5 grid gap-4 sm:grid-cols-2 2xl:grid-cols-3">
                        {catalogProducts.map((product) => {
                          const image = product.images?.[0] || product.thumbnail
                          const selected = selectedCatalogProduct?.id === product.id
                          return (
                            <article className={`overflow-hidden rounded-xl border transition ${selected ? 'border-indigo-400 ring-2 ring-indigo-100' : 'border-slate-200'}`} key={product.id}>
                              {image ? (
                                <img className="h-44 w-full bg-slate-100 object-cover" src={image} alt={product.title} loading="lazy" />
                              ) : (
                                <div className="grid h-44 place-items-center bg-slate-100 text-sm text-slate-400">Imagem indisponível</div>
                              )}
                              <div className="p-4">
                                <div className="mb-2 flex items-center justify-between gap-2">
                                  <span className="rounded-full bg-indigo-50 px-2.5 py-1 text-xs font-medium text-indigo-700">{formatCategory(product.category)}</span>
                                  {product.rating != null && <span className="text-xs text-amber-600">★ {product.rating}</span>}
                                </div>
                                <h2 className="font-semibold">{product.title}</h2>
                                <p className="mt-1 min-h-5 text-xs text-slate-500">{product.brand || 'Produto DummyJSON'}</p>
                                <p className="mt-2 line-clamp-2 min-h-10 text-sm text-slate-500">{product.description || 'Sem descrição.'}</p>
                                <div className="mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
                                  <span className="text-sm font-bold text-slate-800">{money(product.price)}</span>
                                  <button
                                    className={`rounded-lg px-3 py-2 text-xs font-semibold transition ${selected ? 'bg-indigo-100 text-indigo-700' : 'bg-indigo-600 text-white hover:bg-indigo-700'}`}
                                    onClick={() => setSelectedCatalogProduct(product)}
                                  >
                                    {selected ? 'Selecionado' : 'Adicionar à loja'}
                                  </button>
                                </div>
                              </div>
                            </article>
                          )
                        })}
                      </div>
                    )}
                  </section>
                  {selectedCatalogProduct ? (
                    <CatalogPublishForm
                      key={selectedCatalogProduct.id}
                      product={selectedCatalogProduct}
                      sellers={sellers}
                      busy={busy}
                      onSubmit={publishCatalogProduct}
                      onCancel={() => setSelectedCatalogProduct(null)}
                    />
                  ) : (
                    <section className="rounded-2xl border border-dashed border-slate-300 bg-white p-6">
                      <p className="font-semibold">Publique um produto na sua loja</p>
                      <p className="mt-2 text-sm leading-6 text-slate-500">Escolha um produto do catálogo. Os dados e a imagem vêm preenchidos; depois você pode ajustar as informações, definir seu preço de venda e informar o estoque.</p>
                    </section>
                  )}
                </div>
              )}

              {activeTab === 'categories' && (
                <div className="grid items-start gap-6 lg:grid-cols-[minmax(0,1fr)_360px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <SectionHeading title="Categorias" subtitle="Organize o catálogo da loja" />
                    {categories.length === 0 ? <EmptyState text="Cadastre uma categoria para começar." /> : (
                      <div className="mt-5 divide-y divide-slate-100">
                        {categories.map((category) => (
                          <div className="py-4" key={category.id}>
                            <h2 className="font-semibold">{category.name}</h2>
                            <p className="mt-1 text-sm text-slate-500">{category.description || 'Sem descrição.'}</p>
                          </div>
                        ))}
                      </div>
                    )}
                  </section>
                  <CategoryForm busy={busy} onSubmit={(event, body) => submit(event, '/api/categories', body, 'Categoria criada com sucesso.')} />
                </div>
              )}

              {activeTab === 'users' && (
                <div className="grid items-start gap-6 lg:grid-cols-[minmax(0,1fr)_360px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <SectionHeading title="Usuários" subtitle="Clientes e vendedores da plataforma" />
                    {users.length === 0 ? <EmptyState text="Cadastre um vendedor e clientes para começar." /> : (
                      <div className="mt-5 overflow-x-auto">
                        <table className="w-full min-w-[500px] text-left text-sm">
                          <thead className="text-xs uppercase tracking-wide text-slate-400"><tr><th className="pb-3">Nome</th><th className="pb-3">E-mail</th><th className="pb-3">Perfil</th><th className="pb-3">Status</th></tr></thead>
                          <tbody className="divide-y divide-slate-100">
                            {users.map((user) => <tr key={user.id}><td className="py-3 font-medium">{user.name}</td><td className="py-3 text-slate-500">{user.email}</td><td className="py-3">{user.role}</td><td className="py-3">{user.active ? 'Ativo' : 'Inativo'}</td></tr>)}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </section>
                  <UserForm busy={busy} onSubmit={(event, body) => submit(event, '/api/users', body, 'Usuário criado com sucesso.')} />
                </div>
              )}

              {activeTab === 'external' && (
                <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_360px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <SectionHeading title="Referências externas" subtitle={`${externalProducts.length} produtos importados`} />
                    {externalProducts.length === 0 ? <EmptyState text="Cadastre uma referência para reutilizar informações do catálogo externo." /> : (
                      <div className="mt-5 grid gap-4 sm:grid-cols-2">
                        {externalProducts.map((product) => (
                          <article className="overflow-hidden rounded-xl border border-slate-200" key={product.id}>
                            {product.imageUrl ? <img className="h-40 w-full bg-slate-100 object-cover" src={product.imageUrl} alt={product.title} /> : <div className="grid h-40 place-items-center bg-slate-100 text-sm text-slate-400">Sem imagem</div>}
                            <div className="p-4">
                              <p className="text-xs font-semibold uppercase tracking-wide text-indigo-600">{product.provider} · {product.categoryName || 'Sem categoria'}</p>
                              <h2 className="mt-2 font-semibold">{product.title}</h2>
                              <p className="mt-2 line-clamp-2 min-h-10 text-sm text-slate-500">{product.description || 'Sem descrição.'}</p>
                              <p className="mt-3 text-sm font-bold text-slate-700">{product.sourcePrice == null ? 'Preço não informado' : money(product.sourcePrice)}</p>
                            </div>
                          </article>
                        ))}
                      </div>
                    )}
                  </section>
                  <ExternalProductForm categories={categories} busy={busy} onSubmit={(event, body) => submit(event, '/api/external-products', body, 'Referência cadastrada com sucesso.')} />
                </div>
              )}

              {activeTab === 'orders' && (
                <div className="grid items-start gap-6 xl:grid-cols-[minmax(0,1fr)_360px]">
                  <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
                    <SectionHeading title="Pedidos" subtitle={`${orders.length} pedidos registrados`} />
                    {orders.length === 0 ? <EmptyState text="Os novos pedidos aparecerão aqui." /> : (
                      <div className="mt-5 space-y-3">
                        {orders.map((order) => (
                          <article className="rounded-xl border border-slate-200 p-4" key={order.id}>
                            <div className="flex flex-wrap items-center justify-between gap-3">
                              <div><p className="font-semibold">Pedido #{order.id}</p><p className="mt-1 text-sm text-slate-500">{order.customerName} · {new Date(order.createdAt).toLocaleDateString('pt-BR')}</p></div>
                              <span className="rounded-full bg-indigo-50 px-3 py-1 text-xs font-semibold text-indigo-700">{order.status}</span>
                            </div>
                            <ul className="mt-4 space-y-1 border-t border-slate-100 pt-3 text-xs text-slate-500">
                              {order.items.map((item) => <li key={item.id}>{item.quantity} × {item.productTitle} · {money(item.unitPrice)}</li>)}
                            </ul>
                            <div className="mt-3 flex flex-wrap items-center justify-between gap-3">
                              <p className="text-sm text-slate-600">{order.items.length} item(ns) · <strong>{money(order.totalAmount)}</strong></p>
                              <div className="flex gap-2">
                                {order.status === 'PENDING' && <button className="rounded-lg bg-indigo-600 px-3 py-2 text-xs font-semibold text-white hover:bg-indigo-700" onClick={() => updateOrder(order.id, 'CONFIRMED')}>Confirmar</button>}
                                {['PENDING', 'CONFIRMED'].includes(order.status) && <button className="rounded-lg border border-slate-200 px-3 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50" onClick={() => updateOrder(order.id, 'CANCELLED')}>Cancelar</button>}
                                {order.status === 'CONFIRMED' && <button className="rounded-lg bg-emerald-600 px-3 py-2 text-xs font-semibold text-white hover:bg-emerald-700" onClick={() => updateOrder(order.id, 'COMPLETED')}>Concluir</button>}
                              </div>
                            </div>
                          </article>
                        ))}
                      </div>
                    )}
                  </section>
                  <OrderForm products={products} customers={customers} busy={busy} onSubmit={(event, body) => submit(event, '/api/orders', body, 'Pedido criado com sucesso.')} />
                </div>
              )}
            </>
          )}
        </div>
      </main>
    </div>
  )
}

function Metric({ label, value, detail }) {
  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-5">
      <p className="text-sm text-slate-500">{label}</p>
      <div className="mt-3 flex items-end justify-between"><span className="text-3xl font-bold tracking-tight">{value}</span><span className="text-xs text-slate-400">{detail}</span></div>
    </div>
  )
}

function SectionHeading({ title, subtitle }) {
  return <div><h2 className="text-lg font-bold">{title}</h2><p className="mt-1 text-sm text-slate-500">{subtitle}</p></div>
}

function EmptyState({ text }) {
  return <p className="mt-6 rounded-xl bg-slate-50 px-4 py-8 text-center text-sm text-slate-500">{text}</p>
}

function formatCategory(category) {
  return category
    .split('-')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ')
}

function FormCard({ title, subtitle, children, onSubmit }) {
  return (
    <section className="rounded-2xl border border-slate-200 bg-white p-5 md:p-6">
      <SectionHeading title={title} subtitle={subtitle} />
      <form className="mt-5 space-y-4" onSubmit={onSubmit}>{children}</form>
    </section>
  )
}

function Field({ label, children }) {
  return <label className="block space-y-1.5"><span className="text-sm font-medium text-slate-700">{label}</span>{children}</label>
}

const inputClass = 'w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-sm outline-none transition placeholder:text-slate-400 focus:border-indigo-400 focus:ring-4 focus:ring-indigo-50'

function SubmitButton({ busy, label }) {
  return <button className="w-full rounded-xl bg-indigo-600 px-4 py-3 text-sm font-semibold text-white transition hover:bg-indigo-700 disabled:cursor-not-allowed disabled:opacity-60" disabled={busy}>{busy ? 'Salvando...' : label}</button>
}

function ProductForm({ sellers, externalProducts, busy, onSubmit }) {
  return (
    <FormCard title="Novo produto" subtitle="Publique um item no catálogo" onSubmit={(event) => {
      const form = new FormData(event.currentTarget)
      onSubmit(event, {
        sellerId: Number(form.get('sellerId')),
        externalProductId: form.get('externalProductId') ? Number(form.get('externalProductId')) : null,
        title: form.get('title'),
        description: form.get('description'),
        imageUrl: form.get('imageUrl') || null,
        price: Number(form.get('price')),
        stockQuantity: Number(form.get('stockQuantity')),
      })
    }}>
      <Field label="Vendedor"><select className={inputClass} name="sellerId" required disabled={!sellers.length}><option value="">Selecione</option>{sellers.map((seller) => <option key={seller.id} value={seller.id}>{seller.name}</option>)}</select></Field>
      <Field label="Referência externa (opcional)"><select className={inputClass} name="externalProductId"><option value="">Nenhuma</option>{externalProducts.map((product) => <option key={product.id} value={product.id}>{product.title}</option>)}</select></Field>
      <Field label="Nome do produto"><input className={inputClass} name="title" placeholder="Ex.: Teclado mecânico" required maxLength="200" /></Field>
      <Field label="Descrição"><textarea className={inputClass} name="description" rows="3" placeholder="Detalhes do produto" /></Field>
      <Field label="URL da imagem"><input className={inputClass} name="imageUrl" type="url" placeholder="https://" /></Field>
      <div className="grid grid-cols-2 gap-3">
        <Field label="Preço (R$)"><input className={inputClass} name="price" type="number" min="0" step="0.01" required /></Field>
        <Field label="Estoque"><input className={inputClass} name="stockQuantity" type="number" min="0" step="1" defaultValue="0" required /></Field>
      </div>
      {!sellers.length && <p className="text-xs text-amber-700">Cadastre primeiro um usuário com perfil vendedor.</p>}
      <SubmitButton busy={busy} label="Publicar produto" />
    </FormCard>
  )
}

function CatalogPublishForm({ product, sellers, busy, onSubmit, onCancel }) {
  const image = product.images?.[0] || product.thumbnail || ''
  return (
    <FormCard title="Adicionar à loja" subtitle="Revise os dados e configure sua oferta" onSubmit={(event) => {
      const form = new FormData(event.currentTarget)
      onSubmit(event, {
        sellerId: Number(form.get('sellerId')),
        title: form.get('title'),
        description: form.get('description'),
        imageUrl: form.get('imageUrl') || null,
        price: Number(form.get('price')),
        stockQuantity: Number(form.get('stockQuantity')),
      })
    }}>
      {image && <img className="h-40 w-full rounded-xl bg-slate-100 object-cover" src={image} alt={product.title} />}
      <Field label="Vendedor"><select className={inputClass} name="sellerId" required disabled={!sellers.length} defaultValue={sellers[0]?.id || ''}><option value="">Selecione</option>{sellers.map((seller) => <option key={seller.id} value={seller.id}>{seller.name}</option>)}</select></Field>
      <Field label="Nome do produto"><input className={inputClass} name="title" defaultValue={product.title} maxLength="200" required /></Field>
      <Field label="Descrição"><textarea className={inputClass} name="description" rows="3" defaultValue={product.description || ''} /></Field>
      <Field label="URL da imagem"><input className={inputClass} name="imageUrl" type="url" defaultValue={image} /></Field>
      <Field label="Seu preço de venda (R$)"><input className={inputClass} name="price" type="number" min="0" step="0.01" defaultValue={product.price} required /></Field>
      <Field label="Quantidade em estoque"><input className={inputClass} name="stockQuantity" type="number" min="0" step="1" defaultValue="0" required /></Field>
      {!sellers.length && <p className="text-xs text-amber-700">Cadastre primeiro um usuário com perfil vendedor.</p>}
      <SubmitButton busy={busy} label="Publicar na minha loja" />
      <button className="w-full rounded-xl border border-slate-200 px-4 py-2.5 text-sm font-semibold text-slate-600 hover:bg-slate-50" type="button" onClick={onCancel}>Voltar ao catálogo</button>
    </FormCard>
  )
}

function ExternalProductForm({ categories, busy, onSubmit }) {
  return <FormCard title="Nova referência" subtitle="Salve um produto do catálogo externo" onSubmit={(event) => {
    const form = new FormData(event.currentTarget)
    const sourcePrice = form.get('sourcePrice')
    onSubmit(event, {
      provider: form.get('provider'),
      externalProductId: form.get('externalProductId'),
      title: form.get('title'),
      description: form.get('description'),
      imageUrl: form.get('imageUrl') || null,
      sourcePrice: sourcePrice ? Number(sourcePrice) : null,
      categoryId: form.get('categoryId') ? Number(form.get('categoryId')) : null,
    })
  }}>
    <Field label="Provedor"><input className={inputClass} name="provider" defaultValue="DummyJSON" maxLength="80" required /></Field>
    <Field label="ID externo"><input className={inputClass} name="externalProductId" placeholder="ID no provedor" maxLength="120" required /></Field>
    <Field label="Título"><input className={inputClass} name="title" maxLength="200" required /></Field>
    <Field label="Categoria"><select className={inputClass} name="categoryId"><option value="">Sem categoria</option>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select></Field>
    <Field label="Descrição"><textarea className={inputClass} name="description" rows="3" /></Field>
    <Field label="URL da imagem"><input className={inputClass} name="imageUrl" type="url" placeholder="https://" /></Field>
    <Field label="Preço de origem"><input className={inputClass} name="sourcePrice" type="number" min="0" step="0.01" /></Field>
    <SubmitButton busy={busy} label="Salvar referência" />
  </FormCard>
}

function CategoryForm({ busy, onSubmit }) {
  return <FormCard title="Nova categoria" subtitle="Adicione uma categoria" onSubmit={(event) => {
    const form = new FormData(event.currentTarget)
    onSubmit(event, { name: form.get('name'), description: form.get('description') })
  }}>
    <Field label="Nome"><input className={inputClass} name="name" placeholder="Ex.: Periféricos" maxLength="100" required /></Field>
    <Field label="Descrição"><textarea className={inputClass} name="description" rows="4" placeholder="Sobre esta categoria" /></Field>
    <SubmitButton busy={busy} label="Criar categoria" />
  </FormCard>
}

function UserForm({ busy, onSubmit }) {
  return <FormCard title="Novo usuário" subtitle="Crie um cliente ou vendedor" onSubmit={(event) => {
    const form = new FormData(event.currentTarget)
    onSubmit(event, { name: form.get('name'), email: form.get('email'), password: form.get('password'), role: form.get('role') })
  }}>
    <Field label="Nome"><input className={inputClass} name="name" placeholder="Nome completo" maxLength="120" required /></Field>
    <Field label="E-mail"><input className={inputClass} name="email" type="email" placeholder="nome@email.com" maxLength="180" required /></Field>
    <Field label="Senha"><input className={inputClass} name="password" type="password" minLength="6" maxLength="72" required /></Field>
    <Field label="Perfil"><select className={inputClass} name="role"><option value="SELLER">Vendedor</option><option value="CUSTOMER">Cliente</option><option value="ADMIN">Administrador</option></select></Field>
    <SubmitButton busy={busy} label="Criar usuário" />
  </FormCard>
}

function OrderForm({ products, customers, busy, onSubmit }) {
  return <FormCard title="Novo pedido" subtitle="Registre uma compra" onSubmit={(event) => {
    const form = new FormData(event.currentTarget)
    const product = products.find((item) => item.id === Number(form.get('productId')))
    onSubmit(event, {
      customerId: Number(form.get('customerId')),
      sellerId: product.sellerId,
      items: [{ storeProductId: product.id, quantity: Number(form.get('quantity')) }],
    })
  }}>
    <Field label="Cliente"><select className={inputClass} name="customerId" required disabled={!customers.length}><option value="">Selecione</option>{customers.map((customer) => <option key={customer.id} value={customer.id}>{customer.name}</option>)}</select></Field>
    <Field label="Produto"><select className={inputClass} name="productId" required disabled={!products.length}><option value="">Selecione</option>{products.map((product) => <option key={product.id} value={product.id}>{product.title} · {money(product.price)}</option>)}</select></Field>
    <Field label="Quantidade"><input className={inputClass} name="quantity" type="number" min="1" defaultValue="1" required /></Field>
    {(!customers.length || !products.length) && <p className="text-xs text-amber-700">Cadastre clientes e produtos antes de criar pedidos.</p>}
    <SubmitButton busy={busy} label="Criar pedido" />
  </FormCard>
}
