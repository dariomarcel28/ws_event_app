import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../models/event.dart';
import '../../providers/auth_notifier.dart';
import '../../services/event_service.dart';

class EventDetailArgs {
  const EventDetailArgs({required this.eventId, this.initialEvent});

  final int eventId;
  final Event? initialEvent;
}

class EventDetailScreen extends StatefulWidget {
  const EventDetailScreen({super.key, required this.args});

  static const routeName = '/event-detail';

  final EventDetailArgs args;

  @override
  State<EventDetailScreen> createState() => _EventDetailScreenState();
}

class _EventDetailScreenState extends State<EventDetailScreen> {
  Future<Event>? _future;

  @override
  void initState() {
    super.initState();
    final auth = context.read<AuthNotifier>();
    final eventService = context.read<EventService>();
    final token = auth.token;
    if (token != null) {
      _future = eventService.fetchEventDetail(token: token, id: widget.args.eventId);
    }
  }

  @override
  Widget build(BuildContext context) {
    final initial = widget.args.initialEvent;
    final future = _future;
    return Scaffold(
      appBar: AppBar(
        title: const Text('Detalle del evento'),
      ),
      body: future == null
          ? const Center(child: Text('Sesión no disponible'))
          : FutureBuilder<Event>(
              future: future,
              initialData: initial,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting && initial == null) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) {
                  return Center(
                    child: Padding(
                      padding: const EdgeInsets.all(24),
                      child: Text(snapshot.error.toString()),
                    ),
                  );
                }
                final event = snapshot.data ?? initial;
                if (event == null) {
                  return const Center(child: Text('Evento no disponible'));
                }
                return _EventDetailView(event: event);
              },
            ),
    );
  }
}

class _EventDetailView extends StatelessWidget {
  const _EventDetailView({required this.event});

  final Event event;

  @override
  Widget build(BuildContext context) {
    final dateFormat = DateFormat('EEEE d MMMM yyyy', 'es');
    final createdFormat = DateFormat('dd/MM/yyyy HH:mm');
    return SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            event.name,
            style: Theme.of(context).textTheme.headlineSmall,
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              const Icon(Icons.calendar_today_outlined, size: 18),
              const SizedBox(width: 8),
              Text(event.startDate != null
                  ? dateFormat.format(event.startDate!)
                  : 'Fecha por confirmar'),
            ],
          ),
          if (event.endDate != null) ...[
            const SizedBox(height: 8),
            Row(
              children: [
                const Icon(Icons.event_outlined, size: 18),
                const SizedBox(width: 8),
                Text(dateFormat.format(event.endDate!)),
              ],
            ),
          ],
          const SizedBox(height: 16),
          Text(
            'Descripción',
            style: Theme.of(context).textTheme.titleMedium,
          ),
          const SizedBox(height: 8),
          Text(event.description?.isNotEmpty == true
              ? event.description!
              : 'Este evento no cuenta con descripción.'),
          const SizedBox(height: 24),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Metadatos',
                    style: Theme.of(context).textTheme.titleMedium,
                  ),
                  const SizedBox(height: 8),
                  Text('Estado: ${event.status ?? '-'}'),
                  const SizedBox(height: 4),
                  Text('Creado: ${event.createdAt != null ? createdFormat.format(event.createdAt!.toLocal()) : '-'}'),
                  const SizedBox(height: 4),
                  Text('Actualizado: ${event.updatedAt != null ? createdFormat.format(event.updatedAt!.toLocal()) : '-'}'),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}
