class PaginatedResult<T> {
  PaginatedResult({
    required this.items,
    required this.page,
    required this.totalPages,
    required this.isLast,
  });

  final List<T> items;
  final int page;
  final int totalPages;
  final bool isLast;
}
