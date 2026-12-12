package org.example.experiments.dsa.graph;

public class NetFlowEdge implements NetFlowGraphEdge {
    private final Integer from;
    private final Integer to;
    private NetFlowEdge residual;
    private double flow;
    private double weight;
    private final double capacity;
    private final double originalCost;

    public NetFlowEdge(int from, int to, double capacity) {
        this(from, to, capacity, 0 /* unused */);
    }

    public NetFlowEdge(int from, int to, double capacity, double weight) {
        this.from = from;
        this.to = to;
        this.capacity = capacity;
        this.originalCost = this.weight = weight;
    }

    @Override
    public Integer to() {
        return to;
    }

    @Override
    public Integer from() {
        return from;
    }

    @Override
    public double weight() {
        return weight;
    }

    @Override
    public double flow() {
        return flow;
    }

    @Override
    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public void setResidual(NetFlowEdge residual) {
        this.residual = residual;
    }

    public boolean isResidual() {
        return capacity == 0;
    }

    @Override
    public double remainingCapacity() {
        return capacity - flow;
    }

    @Override
    public void augment(double bottleNeck) {
        flow += bottleNeck;
        residual.flow -= bottleNeck;
    }

    @Override
    public double originalCost() {
        return originalCost;
    }
}
