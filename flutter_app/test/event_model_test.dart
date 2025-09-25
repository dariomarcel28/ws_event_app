import 'package:flutter_test/flutter_test.dart';

import 'package:ws_event_app_mobile/src/models/event.dart';

void main() {
  group('Event model', () {
    test('formats date range when both dates exist', () {
      final event = Event(
        id: 1,
        name: 'Evento de prueba',
        description: 'Descripción',
        startDate: DateTime(2024, 5, 10),
        endDate: DateTime(2024, 5, 12),
        status: 1,
        createdAt: DateTime(2024, 5, 1),
        updatedAt: DateTime(2024, 5, 2),
      );

      expect(event.dateRange, '10 May 2024 - 12 May 2024');
    });
  });
}
