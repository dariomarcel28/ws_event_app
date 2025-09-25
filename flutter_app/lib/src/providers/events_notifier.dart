import 'package:flutter/material.dart';

import '../models/event.dart';
import '../models/paginated_result.dart';
import '../services/event_service.dart';
import 'auth_notifier.dart';

class EventsNotifier extends ChangeNotifier {
  EventsNotifier(this._eventService);

  final EventService _eventService;

  AuthNotifier? _auth;
  final List<Event> _events = <Event>[];
  bool _isLoading = false;
  bool _isLoadingMore = false;
  bool _hasMore = true;
  int _page = 0;
  String? errorMessage;

  List<Event> get events => List<Event>.unmodifiable(_events);
  bool get isLoading => _isLoading;
  bool get isLoadingMore => _isLoadingMore;
  bool get hasMore => _hasMore;

  void updateAuth(AuthNotifier auth) {
    final previousStatus = _auth?.status;
    _auth = auth;
    if (auth.status != AuthStatus.authenticated) {
      clear();
    } else if (previousStatus != AuthStatus.authenticated) {
      refresh();
    }
  }

  Future<void> refresh() async {
    if (_auth?.token == null) {
      clear();
      return;
    }
    _events.clear();
    _page = 0;
    _hasMore = true;
    await _fetchPage(reset: true);
  }

  Future<void> loadMore() async {
    if (!_hasMore || _isLoadingMore || _isLoading) {
      return;
    }
    await _fetchPage();
  }

  Future<void> _fetchPage({bool reset = false}) async {
    final token = _auth?.token;
    if (token == null) {
      return;
    }

    if (reset) {
      _isLoading = true;
    } else {
      _isLoadingMore = true;
    }
    errorMessage = null;
    notifyListeners();
    try {
      final PaginatedResult<Event> result =
          await _eventService.fetchEvents(token: token, page: reset ? 0 : _page);
      if (reset) {
        _events
          ..clear()
          ..addAll(result.items);
      } else {
        _events.addAll(result.items);
      }
      _page = result.page + 1;
      _hasMore = !result.isLast;
    } catch (err) {
      errorMessage = err.toString();
    } finally {
      _isLoading = false;
      _isLoadingMore = false;
      notifyListeners();
    }
  }

  void clear() {
    _events.clear();
    _page = 0;
    _hasMore = true;
    errorMessage = null;
    notifyListeners();
  }
}
