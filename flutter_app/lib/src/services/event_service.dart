import '../models/event.dart';
import '../models/paginated_result.dart';
import 'api_client.dart';

class EventService {
  EventService(this._client);

  final ApiClient _client;
  static const int _pageSize = 20;

  Future<PaginatedResult<Event>> fetchEvents({
    required String token,
    int page = 0,
  }) async {
    final response = await _client.get(
      '/events',
      headers: <String, String>{
        'Authorization': 'Bearer $token',
      },
      queryParameters: <String, dynamic>{
        'page': page.toString(),
        'size': _pageSize.toString(),
      },
    );

    if (response.statusCode == 401) {
      throw Exception('Sesión expirada, inicia sesión nuevamente');
    }
    if (response.statusCode != 200) {
      throw Exception('No se pudieron obtener los eventos (${response.statusCode})');
    }

    final Map<String, dynamic> body = _client.decodeBody(response);
    if (body['success'] != true) {
      throw Exception(body['message'] as String? ?? 'Error desconocido');
    }

    final data = body['data'] as Map<String, dynamic>;
    final List<dynamic> content = data['content'] as List<dynamic>? ?? <dynamic>[];
    final events = content
        .map((item) => Event.fromJson(item as Map<String, dynamic>))
        .toList();
    final pageNumber = (data['number'] as num?)?.toInt() ?? page;
    final totalPages = (data['totalPages'] as num?)?.toInt() ?? 1;
    final isLast = data['last'] as bool? ?? true;
    return PaginatedResult<Event>(
      items: events,
      page: pageNumber,
      totalPages: totalPages,
      isLast: isLast,
    );
  }

  Future<Event> fetchEventDetail({required String token, required int id}) async {
    final response = await _client.get(
      '/events/$id',
      headers: <String, String>{
        'Authorization': 'Bearer $token',
      },
    );

    if (response.statusCode == 401) {
      throw Exception('Sesión expirada, inicia sesión nuevamente');
    }
    if (response.statusCode != 200) {
      throw Exception('No se pudo obtener el evento');
    }

    final Map<String, dynamic> body = _client.decodeBody(response);
    if (body['success'] != true) {
      throw Exception(body['message'] as String? ?? 'Error desconocido');
    }

    final data = body['data'] as Map<String, dynamic>;
    return Event.fromJson(data);
  }
}
