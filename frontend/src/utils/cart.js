export function normalizeCartItems(cartResponse) {
  return (cartResponse?.items || []).map((item) => ({
    id: item.productId,
    productId: item.productId,
    name: item.productName,
    quantity: item.quantity,
    price: Number(item.price),
  }));
}
