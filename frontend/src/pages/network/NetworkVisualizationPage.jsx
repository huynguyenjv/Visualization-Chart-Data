import { useEffect, useRef, useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { networkAPI } from '../../api/client';
import * as d3 from 'd3';
import { Search, ZoomIn, ZoomOut, Maximize2 } from 'lucide-react';

const NetworkVisualizationPage = () => {
  const svgRef = useRef(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedNode, setSelectedNode] = useState(null);

  const { data: networkData, isLoading } = useQuery({
    queryKey: ['network'],
    queryFn: () => networkAPI.getGraph(),
  });

  const graph = networkData?.data;

  useEffect(() => {
    if (!graph || !svgRef.current) return;

    // Clear previous visualization
    d3.select(svgRef.current).selectAll('*').remove();

    const width = svgRef.current.clientWidth;
    const height = svgRef.current.clientHeight;

    const svg = d3.select(svgRef.current)
      .attr('width', width)
      .attr('height', height);

    // Add zoom behavior
    const g = svg.append('g');
    const zoom = d3.zoom()
      .scaleExtent([0.1, 4])
      .on('zoom', (event) => {
        g.attr('transform', event.transform);
      });
    svg.call(zoom);

    // Create force simulation
    const simulation = d3.forceSimulation(graph.nodes)
      .force('link', d3.forceLink(graph.edges)
        .id(d => d.id)
        .distance(150))
      .force('charge', d3.forceManyBody().strength(-300))
      .force('center', d3.forceCenter(width / 2, height / 2))
      .force('collision', d3.forceCollide().radius(50));

    // Create arrow markers for directed edges
    svg.append('defs').selectAll('marker')
      .data(['end'])
      .join('marker')
      .attr('id', 'arrow')
      .attr('viewBox', '0 -5 10 10')
      .attr('refX', 25)
      .attr('refY', 0)
      .attr('markerWidth', 6)
      .attr('markerHeight', 6)
      .attr('orient', 'auto')
      .append('path')
      .attr('d', 'M0,-5L10,0L0,5')
      .attr('fill', '#999');

    // Create links
    const link = g.append('g')
      .selectAll('line')
      .data(graph.edges)
      .join('line')
      .attr('stroke', '#999')
      .attr('stroke-opacity', 0.6)
      .attr('stroke-width', d => Math.sqrt(d.weight || 1))
      .attr('marker-end', 'url(#arrow)');

    // Create nodes
    const node = g.append('g')
      .selectAll('circle')
      .data(graph.nodes)
      .join('circle')
      .attr('r', d => d.type === 'DEPARTMENT' ? 20 : 15)
      .attr('fill', d => d.color || (d.type === 'DEPARTMENT' ? '#3B82F6' : '#10B981'))
      .attr('stroke', '#fff')
      .attr('stroke-width', 2)
      .style('cursor', 'pointer')
      .call(d3.drag()
        .on('start', dragstarted)
        .on('drag', dragged)
        .on('end', dragended))
      .on('click', (event, d) => {
        event.stopPropagation();
        setSelectedNode(d);
      })
      .on('mouseover', function() {
        d3.select(this)
          .transition()
          .duration(200)
          .attr('r', d => d.type === 'DEPARTMENT' ? 24 : 18);
      })
      .on('mouseout', function() {
        d3.select(this)
          .transition()
          .duration(200)
          .attr('r', d => d.type === 'DEPARTMENT' ? 20 : 15);
      });

    // Add labels
    const label = g.append('g')
      .selectAll('text')
      .data(graph.nodes)
      .join('text')
      .text(d => d.label)
      .attr('font-size', 12)
      .attr('dx', 25)
      .attr('dy', 4)
      .attr('fill', '#374151')
      .style('pointer-events', 'none');

    // Update positions on simulation tick
    simulation.on('tick', () => {
      link
        .attr('x1', d => d.source.x)
        .attr('y1', d => d.source.y)
        .attr('x2', d => d.target.x)
        .attr('y2', d => d.target.y);

      node
        .attr('cx', d => d.x)
        .attr('cy', d => d.y);

      label
        .attr('x', d => d.x)
        .attr('y', d => d.y);
    });

    // Drag functions
    function dragstarted(event) {
      if (!event.active) simulation.alphaTarget(0.3).restart();
      event.subject.fx = event.subject.x;
      event.subject.fy = event.subject.y;
    }

    function dragged(event) {
      event.subject.fx = event.x;
      event.subject.fy = event.y;
    }

    function dragended(event) {
      if (!event.active) simulation.alphaTarget(0);
      event.subject.fx = null;
      event.subject.fy = null;
    }

    // Filter nodes based on search
    if (searchTerm) {
      const filtered = graph.nodes.filter(n =>
        n.label.toLowerCase().includes(searchTerm.toLowerCase())
      );
      node.style('opacity', d =>
        filtered.some(f => f.id === d.id) ? 1 : 0.1
      );
      label.style('opacity', d =>
        filtered.some(f => f.id === d.id) ? 1 : 0.1
      );
      link.style('opacity', d =>
        filtered.some(f => f.id === d.source.id || f.id === d.target.id) ? 0.6 : 0.1
      );
    } else {
      node.style('opacity', 1);
      label.style('opacity', 1);
      link.style('opacity', 0.6);
    }

    // Cleanup
    return () => {
      simulation.stop();
    };
  }, [graph, searchTerm]);

  const handleZoomIn = () => {
    const svg = d3.select(svgRef.current);
    svg.transition().call(
      d3.zoom().scaleBy,
      1.3
    );
  };

  const handleZoomOut = () => {
    const svg = d3.select(svgRef.current);
    svg.transition().call(
      d3.zoom().scaleBy,
      0.7
    );
  };

  const handleReset = () => {
    const svg = d3.select(svgRef.current);
    svg.transition().call(
      d3.zoom().transform,
      d3.zoomIdentity
    );
    setSelectedNode(null);
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  return (
    <div className="h-full flex flex-col space-y-4">
      {/* Header */}
      <div>
        <h1 className="text-3xl font-bold text-gray-900">Network Visualization</h1>
        <p className="text-gray-600 mt-1">
          Explore relationships between customers and departments
        </p>
      </div>

      {/* Controls */}
      <div className="card">
        <div className="flex items-center gap-4">
          <div className="flex-1 relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-400 w-5 h-5" />
            <input
              type="text"
              placeholder="Search nodes..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="w-full pl-10 pr-4 py-2 border border-gray-300 rounded-lg focus:ring-2 focus:ring-primary-500 focus:border-transparent"
            />
          </div>
          <div className="flex gap-2">
            <button
              onClick={handleZoomIn}
              className="p-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
              title="Zoom In"
            >
              <ZoomIn className="w-5 h-5" />
            </button>
            <button
              onClick={handleZoomOut}
              className="p-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
              title="Zoom Out"
            >
              <ZoomOut className="w-5 h-5" />
            </button>
            <button
              onClick={handleReset}
              className="p-2 border border-gray-300 rounded-lg hover:bg-gray-50 transition-colors"
              title="Reset View"
            >
              <Maximize2 className="w-5 h-5" />
            </button>
          </div>
        </div>

        {/* Legend */}
        <div className="flex items-center gap-6 mt-4 pt-4 border-t border-gray-200">
          <div className="flex items-center gap-2">
            <div className="w-4 h-4 rounded-full bg-blue-500"></div>
            <span className="text-sm text-gray-600">Department</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="w-3 h-3 rounded-full bg-green-500"></div>
            <span className="text-sm text-gray-600">Customer</span>
          </div>
          <div className="text-sm text-gray-500 ml-auto">
            Drag nodes to rearrange • Scroll to zoom • Click node for details
          </div>
        </div>
      </div>

      {/* Visualization */}
      <div className="flex-1 grid grid-cols-1 lg:grid-cols-4 gap-4">
        <div className="lg:col-span-3 card p-0 overflow-hidden">
          <svg ref={svgRef} className="w-full h-full min-h-[600px]"></svg>
        </div>

        {/* Node Details */}
        {selectedNode && (
          <div className="card space-y-4">
            <div className="flex items-center justify-between">
              <h3 className="font-semibold text-gray-900">Node Details</h3>
              <button
                onClick={() => setSelectedNode(null)}
                className="text-gray-400 hover:text-gray-600"
              >
                ×
              </button>
            </div>

            <div className="space-y-3">
              <div>
                <p className="text-sm text-gray-600">Type</p>
                <p className="font-medium text-gray-900">
                  {selectedNode.type === 'DEPARTMENT' ? 'Department' : 'Customer'}
                </p>
              </div>

              <div>
                <p className="text-sm text-gray-600">Name</p>
                <p className="font-medium text-gray-900">{selectedNode.label}</p>
              </div>

              {selectedNode.properties && (
                <>
                  {selectedNode.properties.customerCount !== undefined && (
                    <div>
                      <p className="text-sm text-gray-600">Customers</p>
                      <p className="font-medium text-gray-900">
                        {selectedNode.properties.customerCount}
                      </p>
                    </div>
                  )}

                  {selectedNode.properties.taxCode && (
                    <div>
                      <p className="text-sm text-gray-600">Tax Code</p>
                      <p className="font-medium text-gray-900">
                        {selectedNode.properties.taxCode}
                      </p>
                    </div>
                  )}

                  {selectedNode.properties.status && (
                    <div>
                      <p className="text-sm text-gray-600">Status</p>
                      <span className={`badge badge-${
                        selectedNode.properties.status === 'ACTIVE' ? 'success' : 'info'
                      }`}>
                        {selectedNode.properties.status}
                      </span>
                    </div>
                  )}
                </>
              )}

              <div>
                <p className="text-sm text-gray-600">Connections</p>
                <p className="font-medium text-gray-900">
                  {graph?.edges.filter(e =>
                    e.source === selectedNode.id || e.target === selectedNode.id
                  ).length || 0}
                </p>
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};

export default NetworkVisualizationPage;
